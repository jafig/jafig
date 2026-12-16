package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.processor.builder.StagePlan.Stage;
import com.badminimum.jafig.processor.builder.StagePlan.Transition;
import com.palantir.javapoet.*;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;
import java.util.List;

/**
 Phase 4: turns a validated {@link BuilderSpec} and its {@link StagePlan} into JavaPoet output.
 <p>
 Only interfaces are generated. The entry stage is the outer {@code XBuilder} interface itself, every
 other stage is nested, and the user implements {@code Handler} and returns {@code this}:
 <pre>
 public interface PersonBuilder {                         // = the entry stage (its methods live here)
 public interface &lt;remaining step / state interfaces&gt; ...
 public interface Handler extends PersonBuilder, &lt;all others&gt;  // one method per property, returns Handler
 }
 </pre>
 Handler is a subtype of every stage interface, so one class implementing it can return
 {@code this} from every method. {@code build()} is inherited from the {@code Ready} stage.
 <p>
 Note: the outer interface must not extend a nested one (cyclic inheritance), which is why the entry
 stage's methods are declared on the outer interface directly.
 <p>
 Generics: for {@code Pair<A extends Comparable<A>, B>} every generated interface is declared with the same
 type variables ({@code PairBuilder<A extends Comparable<A>, B>}, {@code Ready<A extends ..., B>}, ...) and every
 reference to a stage or to the target passes them on. Nested interfaces are implicitly static, so they can't
 use the outer interface's type variables and each one has to declare its own copy.
 */
final class BuilderGenerator {
    private static final String HANDLER = "Handler";

    private final Elements elements;

    BuilderGenerator( Elements elements ) {
        this.elements = elements;
    }

    private static ParameterSpec parameter( PropertySpec property ) {
        return ParameterSpec.builder( property.type() , property.methodName() )
                            .addAnnotations( property.paramAnnotations() )
                            .build();
    }

    private static AnnotationSpec generatedAnnotation() {
        return AnnotationSpec.builder( ClassName.get( "javax.annotation.processing" , "Generated" ) )
                             .addMember( "value" , "$S" , BuilderAnnotationProcessor.class.getName() )
                             .build();
    }

    /**
     {@code Foo} stays {@code Foo}, but with type variables it becomes {@code Foo<A, B>}.
     */
    private static TypeName parameterize( ClassName raw , List<TypeVariableName> typeVariables ) {
        return typeVariables.isEmpty()
               ? raw
               : ParameterizedTypeName.get( raw , typeVariables.toArray( new TypeName[0] ) );
    }

    JavaFile generate( BuilderSpec spec , StagePlan plan ) {
        final TypeElement target = spec.target();
        final String packageName = this.elements.getPackageOf( target ).getQualifiedName().toString();

        final ClassName targetClass = ClassName.get( target );
        final String builderSimpleName = spec.builderName();
        final ClassName builderClass = ClassName.get( packageName , builderSimpleName );
        final ClassName handlerClass = builderClass.nestedClass( HANDLER );
        final List<TypeVariableName> typeVariables = spec.typeVariables();
        final Names names = new Names(
                plan , builderClass , parameterize( targetClass , typeVariables ) , typeVariables );

        // Javadoc links must use the raw names, {@link Foo<T>} is not valid
        final TypeSpec.Builder outer = TypeSpec.interfaceBuilder( builderSimpleName )
                                               .addModifiers( Modifier.PUBLIC )
                                               .addTypeVariables( typeVariables )
                                               .addAnnotations( spec.classAnnotations() ) // @NullMarked etc.
                                               .addOriginatingElement( target )
                                               .addJavadoc( "Builder interfaces for {@link $T}.\n" , targetClass )
                                               .addJavadoc(
                                                       "<p>\nThis interface is the entry point. Implement {@link $T} " +
                                                       "and return it as {@link $T}.\n" , handlerClass , builderClass
                                               );

        if ( !this.isJpms( target ) ) {
            outer.addAnnotation( generatedAnnotation() );
        }

        // the generated types are only as visible as the type they build
        if ( target.getModifiers().contains( Modifier.PUBLIC ) ) {
            outer.addModifiers( Modifier.PUBLIC );
        }

        for ( Stage stage : plan.stages() ) {
            if ( stage.name().equals( plan.entry() ) ) {
                this.addStageMethods( outer , stage , names );
            } else {
                outer.addType( this.stageInterface( stage , names ) );
            }
        }
        outer.addType( this.handlerInterface( spec , plan , names ) );

        return JavaFile.builder( packageName , outer.build() ).indent( "    " ).build();
    }

    // ------------------------------------------------------------------ stage interfaces

    private TypeSpec stageInterface( Stage stage , Names names ) {
        final TypeSpec.Builder type = TypeSpec.interfaceBuilder( stage.name() )
                                              .addModifiers( Modifier.PUBLIC , Modifier.STATIC )
                                              .addTypeVariables( names.typeVariables() );
        this.addStageMethods( type , stage , names );
        return type.build();
    }

    /**
     Adds the stage's setters (and build(), if buildable) to either the outer or a nested interface.
     */
    private void addStageMethods( TypeSpec.Builder type , Stage stage , Names names ) {
        for ( Transition transition : stage.methods() ) {
            type.addMethod( MethodSpec.methodBuilder( transition.property().methodName() )
                                      .addModifiers( Modifier.PUBLIC , Modifier.ABSTRACT )
                                      .addParameter( parameter( transition.property() ) )
                                      .returns( names.stage( transition.returns() ) )
                                      .build() );
        }
        if ( stage.buildable() ) {
            type.addMethod( MethodSpec.methodBuilder( "build" )
                                      .addModifiers( Modifier.PUBLIC , Modifier.ABSTRACT )
                                      .returns( names.target() )
                                      .build() );
        }
    }

    // ------------------------------------------------------------------ handler

    private TypeSpec handlerInterface( BuilderSpec spec , StagePlan plan , Names names ) {
        final TypeSpec.Builder handler = TypeSpec.interfaceBuilder( HANDLER )
                                                 .addModifiers( Modifier.PUBLIC , Modifier.STATIC )
                                                 .addTypeVariables( names.typeVariables() )
                                                 .addJavadoc(
                                                         "Implements every stage at once. Each method returns {@code " +
                                                         "Handler}, which is a\n" +
                                                         "subtype of every stage interface, so one class can simply " +
                                                         "return {@code this}.\n" );

        for ( Stage stage : plan.stages() ) {
            handler.addSuperinterface( names.stage( stage.name() ) );
        }
        for ( PropertySpec property : spec.propertySpecs() ) {
            handler.addMethod( MethodSpec.methodBuilder( property.methodName() )
                                         .addModifiers( Modifier.PUBLIC , Modifier.ABSTRACT )
                                         .addParameter( parameter( property ) )
                                         .returns( names.handler() )
                                         .build() );
        }
        return handler.build();
    }

    private boolean isJpms( TypeElement target ) {
        return !this.elements.getModuleOf( target ).isUnnamed();
    }

    /**
     Everything needed to refer to the generated types and to the target, with type variables applied.

     @param builder the outer XBuilder (raw)
     @param target  the built type, e.g. {@code Pair<A, B>}
     */
    private record Names(
            StagePlan plan ,

            ClassName builder ,

            TypeName target ,

            List<TypeVariableName> typeVariables
    ) {
        /**
         The entry stage is the outer interface; every other stage is a nested interface.
         */
        TypeName stage( String stageName ) {
            final ClassName raw = stageName.equals( this.plan.entry() )
                                  ? this.builder
                                  : this.builder.nestedClass( stageName );
            return parameterize( raw , this.typeVariables );
        }

        TypeName handler() {
            return parameterize( this.builder.nestedClass( HANDLER ) , this.typeVariables );
        }
    }
}