package com.badminimum.jafig.impl.utils.immutable;

import com.google.common.collect.ImmutableCollection;
import java.util.Collection;
import java.util.function.Function;

public final class ImmutableUtils {
    private ImmutableUtils() {
    }

    @SuppressWarnings("BoundedWildcard")
    public static <T, I extends ImmutableCollection<T>, C extends Collection<T>> I immutableOrCopy(
            C collection ,
            Class<I> type ,
            Function<C, I> copy
    ) {
        return ( type.isInstance( collection ) )
               ? type.cast( collection )
               : copy.apply( collection );
    }
}
