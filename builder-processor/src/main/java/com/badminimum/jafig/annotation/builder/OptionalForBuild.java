package com.badminimum.jafig.annotation.builder;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.METHOD , ElementType.PARAMETER , ElementType.FIELD , ElementType.RECORD_COMPONENT })
@Retention(RetentionPolicy.SOURCE)
public @interface OptionalForBuild {
    String name() default "";

    /**
     Controls whether this setter remains available after it has been called.
     Defaults to {@link GenerateBuilder#afterSet()}.
     */
    AfterSet afterSet() default AfterSet.INHERIT;

    OptionalAs optionalAs() default OptionalAs.INHERIT;
}
