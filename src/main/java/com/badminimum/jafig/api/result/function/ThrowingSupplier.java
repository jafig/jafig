package com.badminimum.jafig.api.result.function;

@FunctionalInterface
public interface ThrowingSupplier<T> {
    T get() throws Exception;
}
