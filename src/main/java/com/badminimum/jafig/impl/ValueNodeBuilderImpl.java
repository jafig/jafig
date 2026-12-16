package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.ValueNode;
import com.badminimum.jafig.api.ValueNodeBuilder;
import com.badminimum.jafig.api.env.EnvBinding;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.badminimum.jafig.api.validator.Validator;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class ValueNodeBuilderImpl<T extends @Nullable Object>
        implements ValueNodeBuilder.Handler<T> {
    private @Nullable TypedNodePath<T> path;
    private @Nullable T defaultValue;
    private @Nullable Validator<T> validator;
    private @Nullable TypeToken<? extends JafigSerializer<T>> serializer;
    private @Nullable EnvBinding<T> envBinding;

    @Override
    public Handler<T> path( final TypedNodePath<T> path ) {
        this.path = path;
        return this;
    }

    @Override
    public Handler<T> defaultValue(
            @Nullable
            final T defaultValue
    ) {
        this.defaultValue = defaultValue;
        return this;
    }

    @Override
    public Handler<T> validator( final Validator<T> validator ) {
        this.validator = validator;
        return this;
    }

    @Override
    public Handler<T> serializer(
            @Nullable
            final TypeToken<? extends JafigSerializer<T>> serializer
    ) {
        this.serializer = serializer;
        return this;
    }

    @Override
    public Handler<T> env(
            @Nullable
            final EnvBinding<T> env
    ) {
        this.envBinding = env;
        return this;
    }

    // No problem since all required values like path are required and with that are always provided
    @SuppressWarnings({ "NullableProblems" , "DataFlowIssue" })
    @Override
    public ValueNode<T> build() {
        return new ValueNodeImpl<>(
                this.path , this.defaultValue , null , this.validator , this.serializer , this.envBinding );
    }
}