package com.badminimum.jafig.api.env;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.function.Function;

@FunctionalInterface
@NullMarked
public interface EnvAdapter<T extends @Nullable Object>
        extends Function<String, @Nullable T> {}