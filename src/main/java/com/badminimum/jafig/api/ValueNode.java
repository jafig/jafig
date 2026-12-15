package com.badminimum.jafig.api;

import com.badminimum.jafig.api.exception.NotImplementedException;
import com.badminimum.jafig.api.schema.ValueNodeBuilder;
import com.badminimum.jafig.api.schema.ValueNodeSchema;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

@NullMarked
public non-sealed interface ValueNode<T extends @Nullable Object> extends ValueNodeSchema<T> {
    static <T extends @Nullable Object> ValueNodeBuilder<T> builder() {
        throw new NotImplementedException();
    }

    Optional<@NonNull T> value();

    default Optional<@NonNull T> valueOrDefault() {
        return this.value().or(this::defaultValue);
    }

    @Override
    TypeToken<ValueNode<T>> selfTypeToken();
}