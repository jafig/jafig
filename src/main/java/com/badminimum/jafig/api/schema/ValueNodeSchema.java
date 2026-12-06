package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.env.EnvBinding;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.badminimum.jafig.api.validator.Validator;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public non-sealed interface ValueNodeSchema<T> extends NodeSchema {
    @Override
    TypedNodePath<T> path();

    Optional<T> defaultValue();

    Validator<@Nullable T> validator();

    Optional<TypeToken<? extends JafigSerializer<T>>> serializer();

    Optional<EnvBinding<@Nullable T>> env();
}
