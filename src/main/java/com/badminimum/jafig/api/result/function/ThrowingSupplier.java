package com.badminimum.jafig.api.result;

@FunctionalInterface
public interface ThrowingSupplier<T> {
    T get() throws Exception;
}
