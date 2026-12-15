package com.badminimum.jafig.test.processor.builder;

import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.badminimum.jafig.annotation.builder.OptionalForBuild;
import com.badminimum.jafig.annotation.builder.RequiredForBuild;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;

import javax.lang.model.element.*;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Everything related to reading annotations from the model and turning them into JavaPoet specs.
 * <p>
 * Two kinds of annotations exist: declaration annotations (read from the Element) and type-use
 * annotations such as JSpecify's {@code @Nullable} (read from the TypeMirror).
 */
public final class AnnotationCopier {
    // Annotations that must never be copied onto the generated builder.
    private static final Set<String> IGNORED = Set.of(GenerateBuilder.class.getCanonicalName(),
            RequiredForBuild.class.getCanonicalName(),
            OptionalForBuild.class.getCanonicalName(),
            "java.lang.Override",
            "java.lang.FunctionalInterface");

    private AnnotationCopier() {
    }

    static String qualifiedName(AnnotationMirror mirror) {
        return ((TypeElement) mirror.getAnnotationType().asElement()).getQualifiedName().toString();
    }

    private static boolean isCopyable(AnnotationMirror mirror) {
        return !IGNORED.contains(qualifiedName(mirror));
    }

    // Does the annotation's own @Target allow this declaration context?
    private static boolean applicableTo(AnnotationMirror mirror, ElementType context) {
        final Target target = mirror.getAnnotationType().asElement().getAnnotation(Target.class);
        if (target == null) {
            return true; // no @Target = all declaration contexts
        }
        final List<ElementType> allowed = Arrays.asList(target.value());
        if (allowed.contains(context)) {
            return true;
        }
        // TYPE_USE annotations may also appear on type declarations
        return (context == ElementType.TYPE) && allowed.contains(ElementType.TYPE_USE);
    }

    /**
     * Declaration annotations of a property. For records the compiler only keeps an annotation on the
     * component if its @Target allows RECORD_COMPONENT, so the private field is read as well.
     */
    static List<AnnotationMirror> declarationMirrors(TypeElement owner, Element source) {
        final List<AnnotationMirror> result = new ArrayList<>(source.getAnnotationMirrors());
        if (owner.getKind() == ElementKind.RECORD) {
            for (VariableElement field : ElementFilter.fieldsIn(owner.getEnclosedElements())) {
                if (!field.getSimpleName().contentEquals(source.getSimpleName())) {
                    continue;
                }
                for (AnnotationMirror mirror : field.getAnnotationMirrors()) {
                    final boolean present = result
                            .stream()
                            .anyMatch(existing -> qualifiedName(existing).equals(qualifiedName(mirror)));
                    if (!present) {
                        result.add(mirror);
                    }
                }
            }
        }
        return result;
    }

    // Top-level type-use annotations. Nested ones (List<@Nullable String>, arrays) are NOT handled:
    // TypeName.get drops them, so that needs a custom recursive converter.
    static TypeName annotatedTypeName(TypeMirror mirror) {
        final TypeName base = TypeName.get(mirror);
        final List<AnnotationSpec> typeUse = mirror
                .getAnnotationMirrors()
                .stream()
                .filter(AnnotationCopier::isCopyable)
                .map(AnnotationSpec::get)
                .toList();
        return typeUse.isEmpty() ? base : base.annotated(typeUse);
    }

    static List<AnnotationSpec> declarationAnnotations(List<? extends AnnotationMirror> mirrors, TypeMirror type,
            ElementType context) {
        // anything already on the type is emitted through the TypeName, so skip it here
        final Set<String> alreadyOnType = type
                .getAnnotationMirrors()
                .stream()
                .map(AnnotationCopier::qualifiedName)
                .collect(Collectors.toSet());

        final Set<String> seen = new HashSet<>();
        final List<AnnotationSpec> result = new ArrayList<>();
        for (AnnotationMirror mirror : mirrors) {
            final String name = qualifiedName(mirror);
            if (!isCopyable(mirror)
                || alreadyOnType.contains(name)
                || !applicableTo(mirror, context)
                || !seen.add(name)) {
                continue;
            }
            result.add(AnnotationSpec.get(mirror));
        }
        return result;
    }
}
