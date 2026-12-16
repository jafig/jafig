package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.ConfigSettings;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.badminimum.jafig.impl.schema.AbstractConfigSchemaSettings;
import com.google.common.collect.ImmutableMap;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class AbstractConfigSettings
        extends AbstractConfigSchemaSettings
        implements ConfigSettings {
    protected AbstractConfigSettings( ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers ) {
        super( serializers );
    }
}