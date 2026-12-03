package com.badminimum.jafig.api.config.storage;

import org.jspecify.annotations.NullMarked;

import java.io.IOException;
import java.io.OutputStream;

@NullMarked
public interface ConfigSink {
    String describe();

    void write(IoConsumer<? super OutputStream> writer) throws IOException;

    default void writeAll(byte[] bytes) throws IOException {
        this.write((OutputStream out) -> out.write(bytes));
    }
}
