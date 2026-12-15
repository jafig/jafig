package com.badminimum.jafig.test.processor.builder;

import com.badminimum.jafig.annotation.builder.AfterSet;
import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.badminimum.jafig.annotation.builder.OptionalForBuild;
import com.badminimum.jafig.annotation.builder.RequiredForBuild;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;

import javax.lang.model.element.*;
import javax.lang.model.type.MirroredTypeException;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.List;

/**
 * Phase 2 (model): turns compiler Elements into plain {@link BuilderSpec} data.
 * Reports only problems that make reading impossible; contract rules live in {@link BuilderValidator}.
 */
public final class BuilderSpecParser {
    private final Reporter reporter;

    BuilderSpecParser(Reporter reporter) {
        this.reporter = reporter;
    }

    /**
     * @return the spec, or {@code null} if an error was reported
     */
    BuilderSpec parse(TypeElement type) {
        final GenerateBuilder gen = type.getAnnotation(GenerateBuilder.class);
        final TypeMirror implementation = this.readImplementation(gen);

        boolean ok = true;
        final List<PropertySpec> properties = new ArrayList<>();
        for (Element source : this.propertySources(type)) {
            final RequiredForBuild required = source.getAnnotation(RequiredForBuild.class);
            final OptionalForBuild optional = source.getAnnotation(OptionalForBuild.class);

            if ((required == null) && (optional == null)) {
                continue; // not part of the builder
            }
            if ((required != null) && (optional != null)) {
                this.reporter.error(source, "Cannot be both @RequiredForBuild and @OptionalForBuild");
                ok = false;
                continue;
            }
            properties.add(this.toProperty(type, source, gen, required, optional));
        }
        if (!ok) {
            return null;
        }

        final List<AnnotationSpec> classAnnotations =
                AnnotationCopier.declarationAnnotations(type.getAnnotationMirrors(),
                type.asType(),
                ElementType.TYPE);

        return new BuilderSpec(type,
                gen.type(),
                gen.style(),
                implementation,
                classAnnotations,
                List.copyOf(properties));
    }

    private PropertySpec toProperty(TypeElement owner, Element source, GenerateBuilder gen, RequiredForBuild required,
            OptionalForBuild optional) {
        final String name = source.getSimpleName().toString();
        final String explicit = (required != null) ? required.name() : optional.name();
        final String methodName = explicit.isEmpty() ? MethodNames.forStyle(gen.style(), name) : explicit;

        final TypeMirror mirror = this.typeOf(source);
        final TypeName type = AnnotationCopier.annotatedTypeName(mirror);
        final List<AnnotationMirror> declared = AnnotationCopier.declarationMirrors(owner, source);
        final List<AnnotationSpec> fieldAnnotations = AnnotationCopier.declarationAnnotations(declared,
                mirror,
                ElementType.FIELD);
        final List<AnnotationSpec> paramAnnotations = AnnotationCopier.declarationAnnotations(declared,
                mirror,
                ElementType.PARAMETER);

        final AfterSet behavior = (required != null) ? required.afterSet() : optional.afterSet();
        final boolean hideAfterSet = (behavior == AfterSet.INHERIT)
                ? (gen.afterSet() == AfterSet.HIDE)
                : (behavior == AfterSet.HIDE);

        if (required == null) {
            return new PropertySpec.Optional(name,
                    methodName,
                    type,
                    fieldAnnotations,
                    paramAnnotations,
                    source,
                    mirror,
                    hideAfterSet);
        }
        if (required.step() == -1) {
            return new PropertySpec.Required(name,
                    methodName,
                    type,
                    fieldAnnotations,
                    paramAnnotations,
                    source,
                    mirror,
                    hideAfterSet);
        }
        return new PropertySpec.RequiredInOrder(name,
                methodName,
                type,
                fieldAnnotations,
                paramAnnotations,
                source,
                mirror,
                required.step(),
                false);
    }

    private List<? extends Element> propertySources(TypeElement type) {
        return switch (type.getKind()) {
            case RECORD -> type.getRecordComponents();
            case INTERFACE -> ElementFilter
                    .methodsIn(type.getEnclosedElements())
                    .stream()
                    .filter(m -> !m.getModifiers().contains(Modifier.STATIC))
                    .filter(m -> !m.getModifiers().contains(Modifier.DEFAULT))
                    .toList();
            default -> ElementFilter
                    .fieldsIn(type.getEnclosedElements())
                    .stream()
                    .filter(f -> !f.getModifiers().contains(Modifier.STATIC))
                    .toList();
        };
    }

    // For methods, asType() is the method's type, so the return type is what we want.
    private TypeMirror typeOf(Element element) {
        return (element instanceof ExecutableElement method) ? method.getReturnType() : element.asType();
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    private TypeMirror readImplementation(GenerateBuilder gen) {
        try {
            gen.implementation(); // always throws for Class<?> members
            throw new IllegalStateException("unreachable");
        } catch (MirroredTypeException e) {
            final TypeMirror mirror = e.getTypeMirror();
            return (mirror.getKind() == TypeKind.VOID) ? null : mirror;
        }
    }
}