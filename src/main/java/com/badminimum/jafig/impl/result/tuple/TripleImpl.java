package com.badminimum.jafig.impl.result.tuple;

import com.badminimum.jafig.api.result.tuple.Triple;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record TripleImpl<A extends @Nullable Object, B extends @Nullable Object, C extends @Nullable Object>(A first,
                                                                                                             B second,
                                                                                                             C third)
        implements Triple<A, B, C> {
}
