package com.badminimum.jafig.api.config.schema;

import com.badminimum.jafig.api.config.env.EnvBinding;
import com.badminimum.jafig.api.config.node.path.TypedNodePath;
import com.badminimum.jafig.api.config.serialization.JafigSerializer;
import com.badminimum.jafig.api.config.validator.Validator;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public interface ValueNodeSchema<T> extends NodeSchema {
    @Override
    TypedNodePath<T> path();

    Optional<T> defaultValue();

    Validator<@Nullable T> validator();

    Optional<TypeToken<? extends JafigSerializer<T>>> serializer();

    Optional<EnvBinding<@Nullable T>> env();
}
