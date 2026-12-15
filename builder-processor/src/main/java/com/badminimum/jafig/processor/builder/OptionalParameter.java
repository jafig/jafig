package com.badminimum.jafig.processor.builder;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.TypeName;

import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import java.util.Optional;

/**
 * Resolves how Optional properties should appear on builder setter parameters.
 */
final class OptionalParameter {
    private static final ClassName JSPECIFY_NULLABLE = ClassName.get("org.jspecify.annotations", "Nullable");
    private static final String OPTIONAL_FQN = "java.util.Optional";

    private OptionalParameter() {
    }

    static boolean isJavaUtilOptional(TypeMirror mirror) {
        if (mirror.getKind() != TypeKind.DECLARED) {
            return false;
        }
        final Element element = ((DeclaredType) mirror).asElement();
        return (element instanceof TypeElement te) && te.getQualifiedName().contentEquals(OPTIONAL_FQN);
    }

    /**
     * @return the type argument of {@code Optional<X>}, or empty if not an Optional
     */
    static Optional<TypeMirror> typeArgument(TypeMirror optionalMirror) {
        if (!isJavaUtilOptional(optionalMirror)) {
            return Optional.empty();
        }
        final var args = ((DeclaredType) optionalMirror).getTypeArguments();
        return args.isEmpty() ? Optional.empty() : Optional.of(args.getFirst());
    }

    /**
     * Parameter type for the generated setter.
     * <ul>
     *   <li>{@code NULLABLE} + {@code Optional<X>} → {@code @Nullable X}</li>
     *   <li>otherwise → the original annotated type</li>
     * </ul>
     */
    static TypeName parameterType(TypeMirror declared, TypeName annotatedDeclared, boolean unwrapToNullable) {
        if (!unwrapToNullable) {
            return annotatedDeclared;
        }
        return typeArgument(declared).map(arg -> {
            final TypeName unwrapped = AnnotationCopier.annotatedTypeName(arg);
            final AnnotationSpec nullable = AnnotationSpec.builder(JSPECIFY_NULLABLE).build();
            // Avoid stacking @Nullable if the type argument already carries one.
            final boolean alreadyNullable = unwrapped
                    .annotations()
                    .stream()
                    .anyMatch(a -> a.type().equals(JSPECIFY_NULLABLE));
            return alreadyNullable ? unwrapped : unwrapped.annotated(nullable);
        }).orElse(annotatedDeclared);
    }
}