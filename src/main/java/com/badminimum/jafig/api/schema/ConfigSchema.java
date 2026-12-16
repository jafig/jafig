package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.path.SchemaNodePath;
import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ConfigSchema {
    ImmutableMap<SchemaNodePath<? extends NodeSchema>, ? extends NodeSchema> structure();

    ConfigSchemaSettings settings();
}