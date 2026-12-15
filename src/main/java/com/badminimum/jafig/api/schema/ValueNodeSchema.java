package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.annotation.builder.*;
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

@GenerateBuilder(name = "ValueNodeBuilder", type = BuilderType.REQUIRED_FIELDS, afterSet = AfterSet.HIDE)
@NullMarked
public sealed interface ValueNodeSchema<T extends @Nullable Object> extends NodeSchema
        permits ValueNode, AbstractValueNodeSchema {
    @RequiredForBuild
    @Override
    TypedNodePath<T> path();

    @RequiredForBuild
    Optional<@NonNull T> defaultValue();

    @OptionalForBuild
    Validator<T> validator();

    @OptionalForBuild
    Optional<TypeToken<? extends JafigSerializer<@NonNull T>>> serializer();

    @OptionalForBuild
    Optional<EnvBinding<T>> env();
}
