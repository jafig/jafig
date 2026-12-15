package com.badminimum.jafig.api.result.tuple;

public interface Triple<A, B, C> extends Pair<A, B> {
    C third();
}
