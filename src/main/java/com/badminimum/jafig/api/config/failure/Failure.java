package com.badminimum.jafig.api.config.failure;

import com.badminimum.jafig.api.config.node.path.NodePath;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public sealed interface Failure permits Failure.Serialization, Failure.Validation {
    NodePath path();

    String message();

    record Validation(NodePath path, String message, @Nullable Object value) implements Failure {
    }

    record Serialization(NodePath path, String message, @Nullable Throwable cause) implements Failure {
    }
}
