package com.badminimum.jafig.impl.env;

import com.badminimum.jafig.api.env.EnvAdapter;
import com.badminimum.jafig.api.env.EnvBinding;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record EnvBindingImpl<T extends @Nullable Object>(
        String variable ,

        EnvAdapter<T> adapter
)
        implements EnvBinding<T> {
    @Override
    public String toString() {
        return "env(" + this.variable + ')';
    }
}