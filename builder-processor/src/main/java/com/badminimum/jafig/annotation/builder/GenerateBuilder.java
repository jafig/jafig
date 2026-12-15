package com.badminimum.jafig.annotation.builder;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.SOURCE)
public @interface GenerateBuilder {
    String name() default "";

    BuilderType type() default BuilderType.SIMPLE;

    BuilderStyle style() default BuilderStyle.FLUENT;

    /**
     * Default behavior for properties whose {@code afterSet} is {@link AfterSet#INHERIT}.
     */
    AfterSet afterSet() default AfterSet.KEEP;

    OptionalAs optionalAs() default OptionalAs.NULLABLE;
}

