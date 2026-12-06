package com.badminimum.jafig.impl.env;

import com.badminimum.jafig.api.env.EnvAdapter;
import com.badminimum.jafig.api.env.EnvBinding;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public record EnvBindingImpl<T extends @Nullable Object>(String variable, @Nullable EnvAdapter<T> adapter)
        implements EnvBinding<T> {
    @Override
    public @NotNull String toString() {
        return "env(" + this.variable + ')';
    }
}
