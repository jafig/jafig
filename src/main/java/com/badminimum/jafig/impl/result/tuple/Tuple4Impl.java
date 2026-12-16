package com.badminimum.jafig.impl.result.tuple;

import com.badminimum.jafig.api.result.tuple.Tuple4;
import org.jspecify.annotations.Nullable;

@SuppressWarnings("IncorrectFormatting")
public record Tuple4Impl<A extends @Nullable Object, B extends @Nullable Object, C extends @Nullable Object,
                                D extends @Nullable Object>(
        A first ,

        B second ,

        C third ,

        D fourth
)
        implements Tuple4<A, B, C, D> {}