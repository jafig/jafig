package com.badminimum.jafig.api.result;

public interface Tuple4<A, B, C, D> extends Triple<A, B, C> {
    D fourth();
}
