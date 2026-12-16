package com.badminimum.jafig.api.result.tuple;

import com.badminimum.jafig.impl.result.tuple.PairImpl;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Pair<A extends @Nullable Object, B extends @Nullable Object> {
    static <A extends @Nullable Object, B extends @Nullable Object> Pair<A, B> of( A first , B second ) {
        return new PairImpl<>( first , second );
    }

    @Nullable A first();

    @Nullable B second();
}