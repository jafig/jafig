package com.badminimum.jafig.impl.schema;

import com.badminimum.jafig.api.schema.ConfigSchemaSettings;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.google.common.collect.ImmutableMap;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class AbstractConfigSchemaSettings
        implements ConfigSchemaSettings {
    protected final ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers;

    protected AbstractConfigSchemaSettings( ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers ) {
        this.serializers = serializers;
    }

    @Override
    public ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers() {
        return this.serializers;
    }
}