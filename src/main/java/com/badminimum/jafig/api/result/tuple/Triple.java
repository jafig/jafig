package com.badminimum.jafig.api.result.tuple;

import com.badminimum.jafig.impl.result.tuple.PairImpl;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Triple<A extends @Nullable Object, B extends @Nullable Object, C extends @Nullable Object>
        extends Pair<A, B> {
    static <A extends @Nullable Object, B extends @Nullable Object> Pair<A, B> of( A first , B second ) {
        return new PairImpl<>( first , second );
    }

    @Nullable C third();
}