package com.badminimum.jafig.processor.builder;

import com.palantir.javapoet.AnnotationSpec;
import com.palantir.javapoet.TypeName;
import javax.lang.model.element.Element;
import javax.lang.model.type.TypeMirror;
import java.util.List;

sealed interface PropertySpec
        permits PropertySpec.Optional, PropertySpec.Required, PropertySpec.RequiredInOrder {
    String name();

    String methodName();

    TypeName type();

    List<AnnotationSpec> fieldAnnotations();

    List<AnnotationSpec> paramAnnotations();

    Element source();

    TypeMirror mirror();

    boolean hideAfterSet();

    boolean unwrapOptionalToNullable();

    record Optional(
            String name ,

            String methodName ,

            TypeName type ,

            List<AnnotationSpec> fieldAnnotations ,

            List<AnnotationSpec> paramAnnotations ,

            Element source ,

            TypeMirror mirror ,

            boolean hideAfterSet ,

            boolean unwrapOptionalToNullable
    )
            implements PropertySpec {}

    record RequiredInOrder(
            String name ,

            String methodName ,

            TypeName type ,

            List<AnnotationSpec> fieldAnnotations ,

            List<AnnotationSpec> paramAnnotations ,

            Element source ,

            TypeMirror mirror ,

            int step ,

            boolean hideAfterSet ,

            boolean unwrapOptionalToNullable
    )
            implements PropertySpec {}

    record Required(
            String name ,

            String methodName ,

            TypeName type ,

            List<AnnotationSpec> fieldAnnotations ,

            List<AnnotationSpec> paramAnnotations ,

            Element source ,

            TypeMirror mirror ,

            boolean hideAfterSet ,

            boolean unwrapOptionalToNullable
    )
            implements PropertySpec {}
}