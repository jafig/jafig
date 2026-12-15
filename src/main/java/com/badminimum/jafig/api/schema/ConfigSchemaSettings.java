package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.google.common.collect.ImmutableMap;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ConfigSchemaSettings {
    ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers();
}
