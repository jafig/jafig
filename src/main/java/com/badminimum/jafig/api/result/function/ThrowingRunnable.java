package com.badminimum.jafig.api.result;

@FunctionalInterface
public interface ThrowingRunnable {
    void run() throws Exception;
}
