package com.badminimum.jafig.api.env;

import com.badminimum.jafig.impl.env.EnvBindingImpl;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.io.IOException;
import java.nio.file.Path;

@NullMarked
public interface EnvBinding<T extends @Nullable Object> {
    static <T extends @Nullable Object> EnvBinding<T> of( String variable , EnvAdapter<T> adapter ) {
        return new EnvBindingImpl<>( variable , adapter );
    }

    static EnvBinding<String> of( String variable ) {
        return new EnvBindingImpl<>( variable , ( String input ) -> input );
    }

    static EnvBinding<@Nullable Path> path( String variable ) {
        return new EnvBindingImpl<>(
                variable , ( String input ) -> {
            try {
                return Path.of( input ).toRealPath();
            } catch ( IllegalArgumentException | IOException ex ) {
                return null;
            }
        }
        );
    }

    String variable();

    EnvAdapter<T> adapter();

    default @Nullable T resolve() {
        return this.adapter().apply( System.getenv( this.variable() ) );
    }
}
