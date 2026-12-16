package com.badminimum.jafig.api.result.function;

import java.util.Objects;
import java.util.function.Function;

@FunctionalInterface
public interface ThrowingFunction<T, R> {
    R apply( T t ) throws Exception;

    default <V> ThrowingFunction<V, R> compose( Function<? super V, ? extends T> before ) {
        Objects.requireNonNull( before );
        return ( V v ) -> this.apply( before.apply( v ) );
    }

    default <V> ThrowingFunction<T, V> andThen( Function<? super R, ? extends V> after ) {
        Objects.requireNonNull( after );
        return ( T t ) -> after.apply( this.apply( t ) );
    }
}