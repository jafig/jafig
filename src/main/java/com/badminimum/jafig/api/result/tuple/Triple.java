package com.badminimum.jafig.api.result;

public interface Triple<A, B, C> extends Pair<A, B> {
    C third();
}
