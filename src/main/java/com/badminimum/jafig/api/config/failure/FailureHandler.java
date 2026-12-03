package com.badminimum.jafig.api.config.failure;

import org.jspecify.annotations.NullMarked;

@FunctionalInterface
@NullMarked
public interface FailureHandler {
    Resolution handle(Failure failure) throws Exception;

    enum Resolution {
        USE_DEFAULT,
        OMIT_NODE,
        KEEP_VALUE
    }
}
