package com.badminimum.jafig.test.processor.builder;

import com.badminimum.jafig.annotation.builder.BuilderStyle;
import com.badminimum.jafig.annotation.builder.BuilderType;
import com.palantir.javapoet.AnnotationSpec;

import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import java.util.List;

public record BuilderSpec(TypeElement target, BuilderType builderType, BuilderStyle style, TypeMirror implementation,
                          List<AnnotationSpec> classAnnotations, List<PropertySpec> propertySpecs) {
}