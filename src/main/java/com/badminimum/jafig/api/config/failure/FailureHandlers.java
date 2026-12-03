package com.badminimum.jafig.api.config.failure;

import com.badminimum.jafig.api.config.exception.JafigException;
import org.jspecify.annotations.NullMarked;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@NullMarked
public interface FailureHandlers {
    static FailureHandler ignore() {
        return (Failure failure) -> FailureHandler.Resolution.KEEP_VALUE;
    }

    static FailureHandler useDefault() {
        return (Failure failure) -> FailureHandler.Resolution.USE_DEFAULT;
    }

    static FailureHandler failFast() {
        return (Failure failure) -> {throw new JafigException.Unchecked(failure.toString());};
    }

    static FailureHandler failFast(Supplier<? extends Exception> exceptionSupplier) {
        return (Failure failure) -> {throw exceptionSupplier.get();};
    }

    @SuppressWarnings("BoundedWildcard")
    static FailureHandler failFast(Function<Failure, ? extends Exception> exceptionSupplier) {
        return (Failure failure) -> {throw exceptionSupplier.apply(failure);};
    }

    @SuppressWarnings("QuestionableName")
    static FailureHandler logging(Consumer<? super Failure> log, FailureHandler then) {
        return (Failure failure) -> {
            log.accept(failure);
            return then.handle(failure);
        };
    }
}
