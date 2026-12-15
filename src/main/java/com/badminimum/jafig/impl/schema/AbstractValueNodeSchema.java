package com.badminimum.jafig.impl.schema;

import com.badminimum.jafig.api.env.EnvBinding;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.schema.ValueNodeSchema;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.badminimum.jafig.api.validator.Validator;
import com.badminimum.jafig.api.validator.Validators;
import com.badminimum.jafig.impl.ValueNodeImpl;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

@NullMarked
@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public abstract sealed class AbstractValueNodeSchema<T extends @Nullable Object>
        extends AbstractNodeSchema<TypedNodePath<T>> implements ValueNodeSchema<T> permits ValueNodeImpl {
    protected final Optional<@NonNull T> defaultValue;
    protected final Validator<T> validator;
    protected final Optional<TypeToken<? extends JafigSerializer<@NonNull T>>> serializer;
    protected final Optional<EnvBinding<T>> envBinding;
    private @Nullable String toString;

    protected AbstractValueNodeSchema(TypedNodePath<T> path, @Nullable T defaultValue, @Nullable Validator<T> validator,
            @Nullable TypeToken<? extends JafigSerializer<@NonNull T>> serializer, @Nullable EnvBinding<T> envBinding) {
        super(path);
        this.defaultValue = Optional.ofNullable(defaultValue);
        this.validator = (validator != null) ? validator : Validators.empty();
        this.serializer = Optional.ofNullable(serializer);
        this.envBinding = Optional.ofNullable(envBinding);
    }

    @Override
    public TypedNodePath<T> path() {
        return this.path;
    }

    @Override
    public Optional<@NonNull T> defaultValue() {
        return this.defaultValue;
    }

    @Override
    public Validator<T> validator() {
        return this.validator;
    }

    @Override
    public Optional<TypeToken<? extends JafigSerializer<@NonNull T>>> serializer() {
        return this.serializer;
    }

    @Override
    public Optional<EnvBinding<T>> env() {
        return this.envBinding;
    }

    @Override
    public String toString() {
        String result = this.toString;
        if (result == null) {
            result = "AbstractValueNodeSchema{"
                     + "path="
                     + this.path
                     + ", defaultValue="
                     + this.defaultValue
                     + ", validator="
                     + this.validator
                     + ", serializer="
                     + this.serializer
                     + ", envBinding="
                     + this.envBinding
                     + '}';
            this.toString = result;
        }
        return result;
    }
}
