package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.path.NodePath;
import com.google.common.collect.ImmutableMap;

public interface ConfigSchema {
    ImmutableMap<NodePath, ? extends NodeSchema> structure();

    ConfigSchemaSettings settings();
}
