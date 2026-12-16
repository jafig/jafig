package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.badminimum.jafig.annotation.builder.OptionalForBuild;
import com.badminimum.jafig.annotation.builder.RequiredForBuild;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ArrayTypeName;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.ParameterizedTypeName;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeVariableName;
import com.palantir.javapoet.WildcardTypeName;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.TypeParameterElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.TypeVariable;
import javax.lang.model.type.WildcardType;
import javax.lang.model.util.ElementFilter;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 Everything related to reading annotations from the model and turning them into JavaPoet specs.
 <p>
 Two kinds of annotations exist: declaration annotations (read from the Element) and type-use
 annotations such as JSpecify's {@code @Nullable} (read from the TypeMirror).
 */
final class AnnotationCopier {
    // Annotations that must never be copied onto the generated builder.
    private static final Set<String> IGNORED = Set.of(
            GenerateBuilder.class.getCanonicalName() ,
            RequiredForBuild.class.getCanonicalName() ,
            OptionalForBuild.class.getCanonicalName() ,
            "java.lang.Override" , "java.lang.FunctionalInterface"
    );

    private AnnotationCopier() {
    }

    static String qualifiedName( AnnotationMirror mirror ) {
        return ( ( TypeElement ) mirror.getAnnotationType().asElement() ).getQualifiedName().toString();
    }

    private static boolean isCopyable( AnnotationMirror mirror ) {
        return !IGNORED.contains( qualifiedName( mirror ) );
    }

    // Does the annotation's own @Target allow this declaration context?
    private static boolean applicableTo( AnnotationMirror mirror , ElementType context ) {
        final Target target = mirror.getAnnotationType().asElement().getAnnotation( Target.class );
        if ( target == null ) {
            return true; // no @Target = all declaration contexts
        }
        final List<ElementType> allowed = Arrays.asList( target.value() );
        if ( allowed.contains( context ) ) {
            return true;
        }
        // TYPE_USE annotations may also appear on type declarations
        return ( context == ElementType.TYPE ) && allowed.contains( ElementType.TYPE_USE );
    }

    /**
     Declaration annotations of a property. For records the compiler only keeps an annotation on the
     component if its @Target allows RECORD_COMPONENT, so the private field is read as well.
     */
    static List<AnnotationMirror> declarationMirrors( TypeElement owner , Element source ) {
        final List<AnnotationMirror> result = new ArrayList<>( source.getAnnotationMirrors() );
        if ( owner.getKind() == ElementKind.RECORD ) {
            for ( VariableElement field : ElementFilter.fieldsIn( owner.getEnclosedElements() ) ) {
                if ( !field.getSimpleName().contentEquals( source.getSimpleName() ) ) {
                    continue;
                }
                for ( AnnotationMirror mirror : field.getAnnotationMirrors() ) {
                    final boolean present = result.stream()
                                                  .anyMatch( existing -> qualifiedName( existing ).equals(
                                                          qualifiedName( mirror ) ) );
                    if ( !present ) {
                        result.add( mirror );
                    }
                }
            }
        }
        return result;
    }

    /**
     Recursive conversion from {@link TypeMirror} to {@link TypeName} that preserves type-use
     annotations at every level. JavaPoet's {@code TypeName.get} only handles the top-level position,
     so {@code JafigSerializer<@NonNull T>} would otherwise become {@code JafigSerializer<T>}.
     */
    static TypeName annotatedTypeName( TypeMirror mirror ) {
        final TypeName base = switch ( mirror.getKind() ) {
            case DECLARED -> {
                final DeclaredType declared = ( DeclaredType ) mirror;
                final ClassName raw = ClassName.get( ( TypeElement ) declared.asElement() );
                final List<? extends TypeMirror> args = declared.getTypeArguments();
                if ( args.isEmpty() ) {
                    yield raw;
                }
                final TypeName[] converted = args.stream()
                                                 .map( AnnotationCopier::annotatedTypeName )
                                                 .toArray( TypeName[]::new );
                yield ParameterizedTypeName.get( raw , converted );
            }
            case ARRAY -> ArrayTypeName.of( annotatedTypeName( ( ( ArrayType ) mirror ).getComponentType() ) );
            case TYPEVAR -> TypeVariableName.get( ( ( TypeVariable ) mirror ).asElement().getSimpleName().toString() );
            case WILDCARD -> {
                final WildcardType wildcard = ( WildcardType ) mirror;
                if ( wildcard.getExtendsBound() != null ) {
                    yield WildcardTypeName.subtypeOf( annotatedTypeName( wildcard.getExtendsBound() ) );
                }
                if ( wildcard.getSuperBound() != null ) {
                    yield WildcardTypeName.supertypeOf( annotatedTypeName( wildcard.getSuperBound() ) );
                }
                yield WildcardTypeName.subtypeOf( ClassName.get( Object.class ) );
            }
            default -> TypeName.get( mirror );
        };
        final List<AnnotationSpec> typeUse = mirror.getAnnotationMirrors()
                                                   .stream()
                                                   .filter( AnnotationCopier::isCopyable )
                                                   .map( AnnotationSpec::get )
                                                   .toList();
        return typeUse.isEmpty()
               ? base
               : base.annotated( typeUse );
    }

    /**
     Type variable declaration preserving annotated bounds. {@code TypeVariableName.get(TypeParameterElement)}
     calls {@code TypeName.get(bound)}, which drops {@code @Nullable} on e.g. {@code T extends @Nullable Object}.
     Under {@code @NullMarked} that changes the meaning from "nullable" to "non-null", so we can't use it.
     */
    static TypeVariableName typeVariableName( TypeParameterElement parameter ) {
        final String name = parameter.getSimpleName().toString();
        final List<TypeName> bounds = parameter.getBounds()
                                               .stream()
                                               .filter( bound -> !isPlainObjectBound( bound ) )
                                               .map( AnnotationCopier::annotatedTypeName )
                                               .toList();
        if ( bounds.isEmpty() ) {
            return TypeVariableName.get( name );
        }
        return TypeVariableName.get( name , bounds.toArray( new TypeName[0] ) );
    }

    /**
     True for an unannotated {@code java.lang.Object} bound, which is what the compiler reports for an
     implicit bound (e.g. {@code <T>}). Skipping it lets the generated declaration rely on the same
     nullness context the target did, instead of emitting a redundant explicit {@code extends Object}.
     */
    private static boolean isPlainObjectBound( TypeMirror bound ) {
        if ( bound.getKind() != TypeKind.DECLARED ) {
            return false;
        }
        final DeclaredType declared = ( DeclaredType ) bound;
        if ( !declared.getTypeArguments().isEmpty() ) {
            return false;
        }
        if ( !( declared.asElement() instanceof TypeElement element ) ) {
            return false;
        }
        if ( !element.getQualifiedName().contentEquals( "java.lang.Object" ) ) {
            return false;
        }
        return declared.getAnnotationMirrors().stream().noneMatch( AnnotationCopier::isCopyable );
    }

    static List<AnnotationSpec> declarationAnnotations(
            List<? extends AnnotationMirror> mirrors , TypeMirror type ,
            ElementType context
    ) {
        // anything already on the type is emitted through the TypeName, so skip it here
        final Set<String> alreadyOnType = type.getAnnotationMirrors()
                                              .stream()
                                              .map( AnnotationCopier::qualifiedName )
                                              .collect( Collectors.toSet() );

        final Set<String> seen = new HashSet<>();
        final List<AnnotationSpec> result = new ArrayList<>();
        for ( AnnotationMirror mirror : mirrors ) {
            final String name = qualifiedName( mirror );
            if ( !isCopyable( mirror ) || alreadyOnType.contains( name ) || !applicableTo( mirror , context ) ||
                 !seen.add( name ) ) {
                continue;
            }
            result.add( AnnotationSpec.get( mirror ) );
        }
        return result;
    }
}