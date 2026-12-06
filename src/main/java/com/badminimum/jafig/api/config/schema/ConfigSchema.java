package com.badminimum.jafig.api.config.schema;

import com.badminimum.jafig.api.config.node.path.NodePath;
import com.google.common.collect.ImmutableMap;

public interface ConfigSchema {
    ImmutableMap<NodePath, ? extends NodeSchema> structure();

    ConfigSchemaSettings settings();
}
