package com.badminimum.jafig.api.config.storage;

import org.jspecify.annotations.NullMarked;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

@NullMarked
public interface ConfigSource {
    String describe();

    boolean exists() throws IOException;

    InputStream open() throws IOException;

    Optional<Revision> revision() throws IOException;

    default byte[] readAll() throws IOException {
        try (var in = this.open()) {
            return in.readAllBytes();
        }
    }

    record Revision(String value) {
    }
}
