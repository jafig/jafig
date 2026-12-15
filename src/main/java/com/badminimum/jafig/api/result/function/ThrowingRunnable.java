package com.badminimum.jafig.api.result.function;

@FunctionalInterface
public interface ThrowingRunnable {
    void run() throws Exception;
}
