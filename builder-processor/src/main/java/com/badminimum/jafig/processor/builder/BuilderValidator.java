package com.badminimum.jafig.test.processor.builder;

import com.badminimum.jafig.annotation.builder.BuilderType;

import javax.lang.model.SourceVersion;
import javax.lang.model.element.*;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.ElementFilter;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Phase 3: checks the contract and reports every problem it finds on the element it concerns.
 */
public final class BuilderValidator {
    /**
     * Unordered required properties produce 2^n stage interfaces, so n is capped.
     */
    static final int MAX_UNORDERED_REQUIRED = 8;

    private final Reporter reporter;
    private final Types types;
    private final Elements elements;

    BuilderValidator(Reporter reporter, Types types, Elements elements) {
        this.reporter = reporter;
        this.types = types;
        this.elements = elements;
    }

    boolean validate(BuilderSpec spec) {
        final TypeElement target = spec.target();
        final List<PropertySpec> properties = spec.propertySpecs();

        // Structural limits that make everything else meaningless: stop early.
        if (!target.getTypeParameters().isEmpty()) {
            this.reporter.error(target, "Generic types are not supported yet");
            return false;
        }
        if (target.getModifiers().contains(Modifier.PRIVATE)) {
            this.reporter.error(target, "Private types cannot get a generated builder");
            return false;
        }
        if ((target.getKind() == ElementKind.CLASS) && target.getModifiers().contains(Modifier.ABSTRACT)) {
            this.reporter.error(target, "Abstract classes cannot be built. Use an interface with implementation()");
            return false;
        }

        boolean ok = true;
        ok &= this.validateTypeRules(spec, properties);
        ok &= this.validateSteps(properties);
        ok &= this.validateMethodNames(properties);
        ok &= this.validateInterfaceShape(spec, properties);
        ok &= this.validateUnorderedCount(spec, properties);
        ok &= this.validateConstruction(spec);
        return ok;
    }

    private boolean validateTypeRules(BuilderSpec spec, List<PropertySpec> properties) {
        boolean ok = true;
        final boolean anyRequired = properties.stream().anyMatch(p -> !(p instanceof PropertySpec.Optional));

        if (spec.builderType() == BuilderType.SIMPLE) {
            for (PropertySpec property : properties) {
                if (!(property instanceof PropertySpec.Optional)) {
                    this.reporter.error(property.source(), "@RequiredForBuild is not allowed with BuilderType.SIMPLE");
                    ok = false;
                }
            }
        } else if (!anyRequired) {
            this.reporter.error(spec.target(), "BuilderType.REQUIRED_FIELDS needs at least one @RequiredForBuild");
            ok = false;
        }
        return ok;
    }

    private boolean validateSteps(List<PropertySpec> properties) {
        boolean ok = true;
        final List<PropertySpec.RequiredInOrder> ordered = properties
                .stream()
                .filter(PropertySpec.RequiredInOrder.class::isInstance)
                .map(PropertySpec.RequiredInOrder.class::cast)
                .toList();

        for (PropertySpec.RequiredInOrder property : ordered) {
            if (property.step() < 0) {
                this.reporter.error(property.source(), "step must be >= 0 (or omitted for unordered)");
                ok = false;
            }
        }

        final Map<Integer, List<PropertySpec.RequiredInOrder>> byStep = ordered
                .stream()
                .collect(Collectors.groupingBy(PropertySpec.RequiredInOrder::step));
        for (var entry : byStep.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (PropertySpec property : entry.getValue()) {
                    this.reporter.error(property.source(), "Step " + entry.getKey() + " is used more than once");
                }
                ok = false;
            }
        }
        return ok;
    }

    private boolean validateMethodNames(List<PropertySpec> properties) {
        boolean ok = true;
        final Set<String> seen = new HashSet<>();
        for (PropertySpec property : properties) {
            final String name = property.methodName();
            if (!SourceVersion.isIdentifier(name) || SourceVersion.isKeyword(name)) {
                this.reporter.error(property.source(), '\'' + name + "' is not a valid method name");
                ok = false;
            } else if (name.equals("build")) {
                this.reporter.error(property.source(), "'build' is reserved for the generated build() method");
                ok = false;
            } else if (!seen.add(name)) {
                this.reporter.error(property.source(), "Builder method '" + name + "' is defined more than once");
                ok = false;
            }
        }
        return ok;
    }

    private boolean validateInterfaceShape(BuilderSpec spec, List<PropertySpec> properties) {
        if (spec.target().getKind() != ElementKind.INTERFACE) {
            return true;
        }
        boolean ok = true;
        for (PropertySpec property : properties) {
            if ((property.source() instanceof ExecutableElement method) && (!method.getParameters().isEmpty() || (method
                                                                                                                          .getReturnType()
                                                                                                                          .getKind()
                                                                                                                  == TypeKind.VOID))) {
                this.reporter.error(property.source(),
                        "Annotated interface methods must have no parameters and a non-void return type");
                ok = false;
            }
        }
        return ok;
    }

    private boolean validateUnorderedCount(BuilderSpec spec, List<PropertySpec> properties) {
        final long unordered = properties.stream().filter(PropertySpec.Required.class::isInstance).count();
        final long hiddenOptional = properties
                .stream()
                .filter(PropertySpec.Optional.class::isInstance)
                .filter(PropertySpec::hideAfterSet)
                .count();
        final long stateful = unordered + hiddenOptional;
        if (stateful > MAX_UNORDERED_REQUIRED) {
            this.reporter.error(spec.target(),
                    "At most "
                    + MAX_UNORDERED_REQUIRED
                    + " unordered required/hidden optional properties are supported (found "
                    + stateful
                    + "). Give required properties a step or keep optional setters visible");
            return false;
        }
        return true;
    }

    /**
     * Is there something we can call with the annotated properties, in declaration order?
     */
    private boolean validateConstruction(BuilderSpec spec) {
        final TypeElement target = spec.target();
        final TypeElement concrete;

        if (target.getKind() == ElementKind.INTERFACE) {
            final TypeMirror implementation = spec.implementation();
            if (implementation == null) {
                this.reporter.error(target, "Interfaces require GenerateBuilder.implementation()");
                return false;
            }
            if (implementation.getKind() != TypeKind.DECLARED) {
                this.reporter.error(target, "implementation() must be a class or record");
                return false;
            }
            concrete = (TypeElement) ((DeclaredType) implementation).asElement();

            if (((concrete.getKind() != ElementKind.CLASS) && (concrete.getKind() != ElementKind.RECORD)) || concrete
                    .getModifiers()
                    .contains(Modifier.ABSTRACT)) {
                this.reporter.error(target, concrete.getSimpleName() + " must be a concrete class or record");
                return false;
            }
            if (!concrete.getTypeParameters().isEmpty()) {
                this.reporter.error(target, "Generic implementations are not supported yet");
                return false;
            }
            if (!this.types.isAssignable(this.types.erasure(concrete.asType()), this.types.erasure(target.asType()))) {
                this.reporter.error(target, concrete.getSimpleName() + " does not implement " + target.getSimpleName());
                return false;
            }
        } else {
            if (spec.implementation() != null) {
                this.reporter.error(target, "implementation() is only valid on interfaces");
                return false;
            }
            concrete = target;
        }

        final List<TypeMirror> wanted = spec.propertySpecs().stream().map(PropertySpec::mirror).toList();
        final boolean samePackage = this.elements.getPackageOf(concrete).equals(this.elements.getPackageOf(target));

        for (ExecutableElement constructor : ElementFilter.constructorsIn(concrete.getEnclosedElements())) {
            if (!this.matches(constructor, wanted)) {
                continue;
            }
            final Set<Modifier> modifiers = constructor.getModifiers();
            final boolean accessible = !modifiers.contains(Modifier.PRIVATE) && (samePackage || modifiers.contains(
                    Modifier.PUBLIC));
            if (accessible) {
                return true;
            }
            this.reporter.error(target,
                    "The matching constructor of "
                    + concrete.getSimpleName()
                    + " is not accessible from the generated builder");
            return false;
        }

        final String hint = (concrete.getKind() == ElementKind.RECORD)
                ? " (for records every component must be annotated)"
                : "";
        this.reporter.error(target,
                concrete.getSimpleName()
                + " has no constructor matching the annotated properties in declaration order"
                + hint);
        return false;
    }

    private boolean matches(ExecutableElement constructor, List<TypeMirror> wanted) {
        final List<? extends VariableElement> parameters = constructor.getParameters();
        if (parameters.size() != wanted.size()) {
            return false;
        }
        for (int i = 0; i < parameters.size(); i++) {
            if (!this.types.isSameType(parameters.get(i).asType(), wanted.get(i))) {
                return false;
            }
        }
        return true;
    }
}