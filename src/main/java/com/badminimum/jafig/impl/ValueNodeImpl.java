package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.ValueNode;
import com.badminimum.jafig.api.env.EnvBinding;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.badminimum.jafig.api.validator.Validator;
import com.badminimum.jafig.impl.schema.AbstractValueNodeSchema;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Optional;

@NullMarked
@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public non-sealed class ValueNodeImpl<T extends @Nullable Object>
        extends AbstractValueNodeSchema<T>
        implements ValueNode<T> {
    private final Optional<@NonNull T> value;

    @SuppressWarnings("FieldNotUsedInToString")
    private final TypeToken<ValueNode<T>> selfTypeToken;
    private @Nullable String toString;

    public ValueNodeImpl(
            TypedNodePath<T> path , T defaultValue , T value , @Nullable Validator<T> validator ,
            @Nullable TypeToken<? extends JafigSerializer<@NonNull T>> serializer , @Nullable EnvBinding<T> envBinding
    ) {
        super( path , defaultValue , validator , serializer , envBinding );
        this.value = Optional.ofNullable( value );
        this.selfTypeToken = new TypeToken<>() {};
    }

    public ValueNodeImpl(
            TypedNodePath<T> path , T defaultValue , T value , @Nullable Validator<T> validator ,
            @Nullable TypeToken<? extends JafigSerializer<@NonNull T>> serializer
    ) {
        super( path , defaultValue , validator , serializer , null );
        this.value = Optional.ofNullable( value );
        this.selfTypeToken = new TypeToken<>() {};
    }

    public ValueNodeImpl(
            TypedNodePath<T> path , @Nullable T defaultValue , @Nullable Validator<T> validator ,
            @Nullable TypeToken<? extends JafigSerializer<@NonNull T>> serializer , EnvBinding<T> envBinding
    ) {
        super( path , defaultValue , validator , serializer , envBinding );
        this.value = Optional.ofNullable( envBinding.resolve() );
        this.selfTypeToken = new TypeToken<>() {};
    }

    @Override
    public Optional<@NonNull T> value() {
        return this.value;
    }

    @Override
    public TypeToken<ValueNode<T>> selfTypeToken() {
        return this.selfTypeToken;
    }

    @Override
    public String toString() {
        var result = this.toString;
        if ( result == null ) {
            result = "ValueNodeImpl{" + "path=" + this.path + ", value=" + this.value + ", defaultValue=" +
                     this.defaultValue + ", validator=" + this.validator + ", serializer=" + this.serializer +
                     ", envBinding=" + this.envBinding + '}';
            this.toString = result;
        }
        return result;
    }
}