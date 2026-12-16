package com.badminimum.jafig.api;

import com.badminimum.jafig.annotation.builder.AfterSet;
import com.badminimum.jafig.annotation.builder.BuilderType;
import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.badminimum.jafig.api.schema.ValueNodeSchema;
import com.badminimum.jafig.impl.ValueNodeBuilderImpl;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Optional;

@GenerateBuilder(
        type = BuilderType.REQUIRED_FIELDS, afterSet = AfterSet.HIDE
)
@NullMarked
public non-sealed interface ValueNode<T extends @Nullable Object>
        extends ValueNodeSchema<T> {
    static <T extends @Nullable Object> ValueNodeBuilder<T> builder() {
        return new ValueNodeBuilderImpl<>();
    }

    Optional<@NonNull T> value();

    default Optional<@NonNull T> valueOrDefault() {
        return this.value().or( this::defaultValue );
    }

    @Override
    TypeToken<ValueNode<T>> selfTypeToken();
}