package com.badminimum.jafig.api.config.schema;

import com.badminimum.jafig.api.config.serialization.JafigSerializer;
import com.google.common.collect.ImmutableMap;
import com.google.common.reflect.TypeToken;

public interface ConfigSchemaSettings {
    ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers();
}
