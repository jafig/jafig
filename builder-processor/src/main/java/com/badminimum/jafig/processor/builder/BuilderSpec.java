package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.annotation.builder.BuilderStyle;
import com.badminimum.jafig.annotation.builder.BuilderType;
import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeVariableName;
import javax.lang.model.element.TypeElement;
import java.util.List;

record BuilderSpec(
        TypeElement target ,

        String builderName ,

        BuilderType builderType ,

        BuilderStyle style ,

        List<AnnotationSpec> classAnnotations ,

        List<TypeVariableName> typeVariables ,

        List<PropertySpec> propertySpecs
) {}