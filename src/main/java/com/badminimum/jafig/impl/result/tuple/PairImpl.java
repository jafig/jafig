package com.badminimum.jafig.impl.result.tuple;

import com.badminimum.jafig.api.result.tuple.Pair;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record PairImpl<A extends @Nullable Object, B extends @Nullable Object>(
        A first ,

        B second
)
        implements Pair<A, B> {}