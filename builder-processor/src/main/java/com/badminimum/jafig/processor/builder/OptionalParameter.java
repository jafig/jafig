package com.badminimum.jafig.processor.builder;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import java.util.List;
import java.util.Optional;

/**
 Resolves how Optional properties should appear on builder setter parameters.
 */
final class OptionalParameter {
    private static final ClassName JSPECIFY_NONNULL = ClassName.get( "org.jspecify.annotations" , "NonNull" );
    private static final ClassName JSPECIFY_NULLABLE = ClassName.get( "org.jspecify.annotations" , "Nullable" );
    private static final String OPTIONAL_FQN = "java.util.Optional";

    private OptionalParameter() {
    }

    static boolean isJavaUtilOptional( TypeMirror mirror ) {
        if ( mirror.getKind() != TypeKind.DECLARED ) {
            return false;
        }
        final Element element = ( ( DeclaredType ) mirror ).asElement();
        return ( element instanceof TypeElement te ) && te.getQualifiedName().contentEquals( OPTIONAL_FQN );
    }

    static Optional<TypeMirror> typeArgument( TypeMirror optionalMirror ) {
        if ( !isJavaUtilOptional( optionalMirror ) ) {
            return Optional.empty();
        }
        final var args = ( ( DeclaredType ) optionalMirror ).getTypeArguments();
        return args.isEmpty()
               ? Optional.empty()
               : Optional.of( args.getFirst() );
    }

    /**
     Parameter type for the generated setter.
     <ul>
     <li>{@code NULLABLE} + {@code Optional<X>} → {@code @Nullable X}</li>
     <li>otherwise → the original annotated type</li>
     </ul>
     */
    static TypeName parameterType( TypeMirror declared , TypeName annotatedDeclared , boolean unwrapToNullable ) {
        if ( !unwrapToNullable ) {
            return annotatedDeclared;
        }
        return typeArgument( declared ).map( arg -> {
            TypeName unwrapped = AnnotationCopier.annotatedTypeName( arg );
            // The parameter itself is nullable; a conflicting @NonNull on the outer position would be wrong
            unwrapped = withoutOuterNonNull( unwrapped );
            final AnnotationSpec nullable = AnnotationSpec.builder( JSPECIFY_NULLABLE ).build();
            final boolean alreadyNullable = unwrapped.annotations()
                                                     .stream()
                                                     .anyMatch( a -> a.type().equals( JSPECIFY_NULLABLE ) );
            return alreadyNullable
                   ? unwrapped
                   : unwrapped.annotated( nullable );
        } ).orElse( annotatedDeclared );
    }

    private static TypeName withoutOuterNonNull( TypeName type ) {
        final List<AnnotationSpec> annotations = type.annotations();
        if ( annotations.stream().noneMatch( a -> a.type().equals( JSPECIFY_NONNULL ) ) ) {
            return type;
        }
        final List<AnnotationSpec> kept = annotations.stream()
                                                     .filter( a -> !a.type().equals( JSPECIFY_NONNULL ) )
                                                     .toList();
        return type.withoutAnnotations().annotated( kept );
    }
}