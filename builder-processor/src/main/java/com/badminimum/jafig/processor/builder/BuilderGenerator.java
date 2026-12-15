package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.processor.builder.StagePlan.Stage;
import com.badminimum.jafig.processor.builder.StagePlan.Transition;
import com.palantir.javapoet.*;

import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.Elements;

/**
 * Phase 4: turns a validated {@link BuilderSpec} and its {@link StagePlan} into JavaPoet output.
 * <p>
 * Only interfaces are generated. The entry stage is the outer {@code XBuilder} interface itself, every
 * other stage is nested, and the user implements {@code Handler} and returns {@code this}:
 * <pre>
 *   public interface PersonBuilder {                         // = the entry stage (its methods live here)
 *       public interface &lt;remaining step / state interfaces&gt; ...
 *       public interface Handler extends PersonBuilder, &lt;all others&gt;  // one method per property, returns Handler
 *   }
 * </pre>
 * Handler is a subtype of every stage interface, so one class implementing it can return
 * {@code this} from every method. {@code build()} is inherited from the {@code Ready} stage.
 * <p>
 * Note: the outer interface must not extend a nested one (cyclic inheritance), which is why the entry
 * stage's methods are declared on the outer interface directly.
 */
final class BuilderGenerator {
    private static final String HANDLER = "Handler";

    private final Elements elements;

    BuilderGenerator(Elements elements) {
        this.elements = elements;
    }

    private static ParameterSpec parameter(PropertySpec property) {
        return ParameterSpec
                .builder(property.type(), property.methodName())
                .addAnnotations(property.paramAnnotations())
                .build();
    }

    private static AnnotationSpec generatedAnnotation() {
        return AnnotationSpec
                .builder(ClassName.get("javax.annotation.processing", "Generated"))
                .addMember("value", "$S", BuilderAnnotationProcessor.class.getName())
                .build();
    }

    /**
     * The entry stage is the outer interface; every other stage is a nested interface.
     */
    private static ClassName stageType(String stageName, StagePlan plan, ClassName builderName) {
        return stageName.equals(plan.entry()) ? builderName : builderName.nestedClass(stageName);
    }

    JavaFile generate(BuilderSpec spec, StagePlan plan) {
        final TypeElement target = spec.target();
        final String packageName = this.elements.getPackageOf(target).getQualifiedName().toString();

        final ClassName targetName = ClassName.get(target);
        final String builderSimpleName = String.join("", targetName.simpleNames()) + "Builder";
        final ClassName builderName = ClassName.get(packageName, builderSimpleName);
        final ClassName handlerName = builderName.nestedClass(HANDLER);

        final TypeSpec.Builder outer = TypeSpec
                .interfaceBuilder(builderSimpleName)
                .addModifiers(Modifier.PUBLIC)
                .addAnnotations(spec.classAnnotations()) // @NullMarked etc.
                .addOriginatingElement(target)
                .addJavadoc("Builder interfaces for {@link $T}.\n", targetName)
                .addJavadoc(
                        "<p>\nThis interface is the entry point. Implement {@link $T} and return it as {@link $T}.\n",
                        handlerName,
                        builderName);
        
        if (!this.isJpms(target)) {
            outer.addAnnotation(generatedAnnotation());
        }

        // the generated types are only as visible as the type they build
        if (target.getModifiers().contains(Modifier.PUBLIC)) {
            outer.addModifiers(Modifier.PUBLIC);
        }

        for (Stage stage : plan.stages()) {
            if (stage.name().equals(plan.entry())) {
                this.addStageMethods(outer, stage, plan, builderName, targetName);
            } else {
                outer.addType(this.stageInterface(stage, plan, builderName, targetName));
            }
        }
        outer.addType(this.handlerInterface(spec, plan, builderName, handlerName));

        return JavaFile.builder(packageName, outer.build()).indent("    ").build();
    }

    // ------------------------------------------------------------------ stage interfaces

    private TypeSpec stageInterface(Stage stage, StagePlan plan, ClassName builderName, ClassName targetName) {
        final TypeSpec.Builder type = TypeSpec
                .interfaceBuilder(stage.name())
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC);
        this.addStageMethods(type, stage, plan, builderName, targetName);
        return type.build();
    }

    /**
     * Adds the stage's setters (and build(), if buildable) to either the outer or a nested interface.
     */
    private void addStageMethods(TypeSpec.Builder type, Stage stage, StagePlan plan, ClassName builderName,
            ClassName targetName) {
        for (Transition transition : stage.methods()) {
            type.addMethod(MethodSpec
                    .methodBuilder(transition.property().methodName())
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .addParameter(parameter(transition.property()))
                    .returns(stageType(transition.returns(), plan, builderName))
                    .build());
        }
        if (stage.buildable()) {
            type.addMethod(MethodSpec
                    .methodBuilder("build")
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .returns(targetName)
                    .build());
        }
    }

    // ------------------------------------------------------------------ handler

    private TypeSpec handlerInterface(BuilderSpec spec, StagePlan plan, ClassName builderName, ClassName handlerName) {
        final TypeSpec.Builder handler = TypeSpec
                .interfaceBuilder(HANDLER)
                .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
                .addJavadoc("Implements every stage at once. Each method returns {@code Handler}, which is a\n"
                            + "subtype of every stage interface, so one class can simply return {@code this}.\n");

        for (Stage stage : plan.stages()) {
            handler.addSuperinterface(stageType(stage.name(), plan, builderName));
        }
        for (PropertySpec property : spec.propertySpecs()) {
            handler.addMethod(MethodSpec
                    .methodBuilder(property.methodName())
                    .addModifiers(Modifier.PUBLIC, Modifier.ABSTRACT)
                    .addParameter(parameter(property))
                    .returns(handlerName)
                    .build());
        }
        return handler.build();
    }

    private boolean isJpms(TypeElement target) {
        return !this.elements.getModuleOf(target).isUnnamed();
    }
}