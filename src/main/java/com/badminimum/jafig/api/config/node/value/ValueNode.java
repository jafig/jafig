package com.badminimum.jafig.api.config.node.value;

import com.badminimum.jafig.api.config.schema.ValueNodeSchema;

import java.util.Optional;

public interface ValueNode<T> extends ValueNodeSchema<T> {
    Optional<T> value();

    default Optional<T> valueOrDefault() {
        return this.value().or(this::defaultValue);
    }
}