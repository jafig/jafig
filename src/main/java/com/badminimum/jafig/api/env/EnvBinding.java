package com.badminimum.jafig.api.env;

import com.badminimum.jafig.impl.env.EnvBindingImpl;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;

@NullMarked
public interface EnvBinding<T extends @Nullable Object> {
    static EnvBindingImpl<@Nullable Path> path(String key) {
        return new EnvBindingImpl<>(key, (String input) -> {
            try {
                return Path.of(input).toRealPath();
            } catch (IllegalArgumentException | IOException ex) {
                return null;
            }
        });
    }

    String variable();

    @Nullable EnvAdapter<T> adapter();
}
