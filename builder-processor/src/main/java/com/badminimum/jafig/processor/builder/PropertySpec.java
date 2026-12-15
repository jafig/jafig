package com.badminimum.jafig.test.processor.builder;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;

import javax.lang.model.element.Element;
import javax.lang.model.type.TypeMirror;
import java.util.List;

public sealed interface PropertySpec
        permits PropertySpec.Optional, PropertySpec.Required, PropertySpec.RequiredInOrder {
    String name();

    String methodName();

    TypeName type();

    List<AnnotationSpec> fieldAnnotations();

    List<AnnotationSpec> paramAnnotations();

    Element source();

    TypeMirror mirror();

    boolean hideAfterSet();

    record Optional(String name, String methodName, TypeName type, List<AnnotationSpec> fieldAnnotations,
                    List<AnnotationSpec> paramAnnotations, Element source, TypeMirror mirror, boolean hideAfterSet)
            implements PropertySpec {
    }

    record RequiredInOrder(String name, String methodName, TypeName type, List<AnnotationSpec> fieldAnnotations,
                           List<AnnotationSpec> paramAnnotations, Element source, TypeMirror mirror, int step,
                           boolean hideAfterSet) implements PropertySpec {
    }

    record Required(String name, String methodName, TypeName type, List<AnnotationSpec> fieldAnnotations,
                    List<AnnotationSpec> paramAnnotations, Element source, TypeMirror mirror, boolean hideAfterSet)
            implements PropertySpec {
    }
}
