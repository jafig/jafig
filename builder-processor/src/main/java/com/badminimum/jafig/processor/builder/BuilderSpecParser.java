package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.annotation.builder.AfterSet;
import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.badminimum.jafig.annotation.builder.OptionalAs;
import com.badminimum.jafig.annotation.builder.OptionalForBuild;
import com.badminimum.jafig.annotation.builder.RequiredForBuild;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeVariableName;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import javax.lang.model.util.Types;
import java.lang.annotation.ElementType;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 Phase 2 (model): turns compiler Elements into plain {@link BuilderSpec} data.
 Reports only problems that make reading impossible; contract rules live in {@link BuilderValidator}.
 */
final class BuilderSpecParser {
    private final Reporter reporter;
    private final Types types;

    BuilderSpecParser( Reporter reporter , final Types types ) {
        this.reporter = reporter;
        this.types = types;
    }

    /**
     {@code Person} -> {@code PersonBuilder}, nested {@code Outer.Inner} -> {@code OuterInnerBuilder}.
     */
    private static String defaultBuilderName( TypeElement type ) {
        final Deque<String> names = new ArrayDeque<>();
        Element current = type;
        while ( current instanceof TypeElement typeElement ) {
            names.addFirst( typeElement.getSimpleName().toString() );
            current = typeElement.getEnclosingElement();
        }
        return String.join( "" , names ) + "Builder";
    }

    /**
     @return the spec, or {@code null} if an error was reported
     */
    BuilderSpec parse( TypeElement type ) {
        final GenerateBuilder gen = type.getAnnotation( GenerateBuilder.class );

        boolean ok = true;
        final List<PropertySpec> properties = new ArrayList<>();
        for ( Element source : this.propertySources( type ) ) {
            final RequiredForBuild required = source.getAnnotation( RequiredForBuild.class );
            final OptionalForBuild optional = source.getAnnotation( OptionalForBuild.class );

            if ( ( required == null ) && ( optional == null ) ) {
                continue; // not part of the builder
            }
            if ( ( required != null ) && ( optional != null ) ) {
                this.reporter.error( source , "Cannot be both @RequiredForBuild and @OptionalForBuild" );
                ok = false;
                continue;
            }
            properties.add( this.toProperty( type , source , gen , required , optional ) );
        }
        if ( !ok ) {
            return null;
        }

        final List<AnnotationSpec> classAnnotations = AnnotationCopier.declarationAnnotations(
                type.getAnnotationMirrors() , type.asType() , ElementType.TYPE );

        // declared type parameters of the target, bounds included (e.g. T extends Comparable<T>)
        final List<TypeVariableName> typeVariables = type.getTypeParameters()
                                                         .stream()
                                                         .map( AnnotationCopier::typeVariableName )
                                                         .toList();

        final String builderName = gen.name().isEmpty()
                                   ? defaultBuilderName( type )
                                   : gen.name();

        return new BuilderSpec(
                type , builderName , gen.type() , gen.style() , classAnnotations , typeVariables ,
                                List.copyOf( properties )
        );
    }

    private PropertySpec toProperty(
            TypeElement owner , Element source , GenerateBuilder gen ,
            RequiredForBuild required , OptionalForBuild optional
    ) {
        final String name = source.getSimpleName().toString();
        final String explicit = ( required != null )
                                ? required.name()
                                : optional.name();
        final String methodName = explicit.isEmpty()
                                  ? MethodNames.forStyle( gen.style() , name )
                                  : explicit;

        final TypeMirror mirror = this.typeOf( source );
        final TypeName rawAnnotated = AnnotationCopier.annotatedTypeName( mirror );

        final OptionalAs propertyMode = ( required != null )
                                        ? required.optionalAs()
                                        : optional.optionalAs();
        final OptionalAs effective = ( propertyMode == OptionalAs.INHERIT )
                                     ? gen.optionalAs()
                                     : propertyMode;
        final boolean unwrapToNullable = ( effective == OptionalAs.NULLABLE );

        final TypeName type = OptionalParameter.parameterType( mirror , rawAnnotated , unwrapToNullable );

        final List<AnnotationMirror> declared = AnnotationCopier.declarationMirrors( owner , source );
        final List<AnnotationSpec> fieldAnnotations = AnnotationCopier.declarationAnnotations(
                declared , mirror ,
                ElementType.FIELD
        );
        final List<AnnotationSpec> paramAnnotations = AnnotationCopier.declarationAnnotations(
                declared , mirror ,
                ElementType.PARAMETER
        );

        final AfterSet behavior = ( required != null )
                                  ? required.afterSet()
                                  : optional.afterSet();
        final boolean hideAfterSet = ( behavior == AfterSet.INHERIT )
                                     ? ( gen.afterSet() == AfterSet.HIDE )
                                     : ( behavior == AfterSet.HIDE );

        if ( required == null ) {
            return new PropertySpec.Optional(
                    name , methodName , type , fieldAnnotations , paramAnnotations , source , mirror , hideAfterSet ,
                    unwrapToNullable
            );
        }
        if ( required.step() == -1 ) {
            return new PropertySpec.Required(
                    name , methodName , type , fieldAnnotations , paramAnnotations , source , mirror , hideAfterSet ,
                    unwrapToNullable
            );
        }
        return new PropertySpec.RequiredInOrder(
                name , methodName , type , fieldAnnotations , paramAnnotations , source , mirror , required.step() ,
                false , unwrapToNullable
        );
    }

    /**
     Properties declared on {@code type} <em>and</em> on every type it inherits from.
     BFS order so a child's declaration wins over a shadowed one from an ancestor;
     a name is only collected once.
     */
    private List<? extends Element> propertySources( TypeElement type ) {
        final List<Element> collected = new ArrayList<>();
        final Set<String> seenNames = new HashSet<>();
        final Set<String> visited = new HashSet<>();
        final Deque<TypeElement> queue = new ArrayDeque<>();
        queue.add( type );

        while ( !queue.isEmpty() ) {
            final TypeElement current = queue.poll();
            final String fqn = current.getQualifiedName().toString();
            if ( !visited.add( fqn ) ) {
                continue;
            }
            // Object and Record have no user properties and would only waste a step
            if ( fqn.equals( "java.lang.Object" ) || fqn.equals( "java.lang.Record" ) ) {
                continue;
            }

            for ( Element candidate : this.directPropertySources( current ) ) {
                if ( seenNames.add( candidate.getSimpleName().toString() ) ) {
                    collected.add( candidate );
                }
            }

            for ( TypeMirror supertype : this.types.directSupertypes( current.asType() ) ) {
                if ( ( supertype instanceof DeclaredType declared ) &&
                     ( declared.asElement() instanceof TypeElement superElement ) ) {
                    queue.add( superElement );
                }
            }
        }
        return collected;
    }

    private List<? extends Element> directPropertySources( TypeElement type ) {
        return switch ( type.getKind() ) {
            case RECORD -> type.getRecordComponents();
            case INTERFACE -> ElementFilter.methodsIn( type.getEnclosedElements() )
                                           .stream()
                                           .filter( m -> !m.getModifiers().contains( Modifier.STATIC ) )
                                           .filter( m -> !m.getModifiers().contains( Modifier.DEFAULT ) )
                                           .toList();
            default -> ElementFilter.fieldsIn( type.getEnclosedElements() )
                                    .stream()
                                    .filter( f -> !f.getModifiers().contains( Modifier.STATIC ) )
                                    .toList();
        };
    }

    // For methods, asType() is the method's type, so the return type is what we want.
    private TypeMirror typeOf( Element element ) {
        return ( element instanceof ExecutableElement method )
               ? method.getReturnType()
               : element.asType();
    }
}