package com.badminimum.jafig.api.result.tuple;

import com.badminimum.jafig.impl.result.tuple.Tuple4Impl;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("IncorrectFormatting")
@NullMarked
public interface Tuple4<A extends @Nullable Object, B extends @Nullable Object, C extends @Nullable Object,
                               D extends @Nullable Object>
        extends Triple<A, B, C> {
    static <A extends @Nullable Object, B extends @Nullable Object, C extends @Nullable Object,
                   D extends @Nullable Object> Tuple4<A, B, C, D> of(
            A first , B second , C third , D fourth ) {
        return new Tuple4Impl<>( first , second , third , fourth );
    }

    @Nullable D fourth();
}