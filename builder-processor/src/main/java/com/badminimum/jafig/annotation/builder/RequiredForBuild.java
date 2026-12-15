package com.badminimum.jafig.annotation.builder;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.SOURCE)
public @interface RequiredForBuild {
    int step() default -1;

    String name() default "";

    /**
     * Controls whether this setter remains available after it has been called.
     * Defaults to {@link GenerateBuilder#afterSet()}. For ordered properties (step != -1),
     * this setting is ignored because the builder already advances to the next step.
     */
    AfterSet afterSet() default AfterSet.INHERIT;

    OptionalAs optionalAs() default OptionalAs.INHERIT;
}
