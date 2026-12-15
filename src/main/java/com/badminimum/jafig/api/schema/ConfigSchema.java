package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.path.NodePath;
import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ConfigSchema {
    ImmutableMap<NodePath, ? extends NodeSchema> structure();

    ConfigSchemaSettings settings();
}
