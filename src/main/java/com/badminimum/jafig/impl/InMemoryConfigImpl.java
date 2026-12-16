package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.ConfigSettings;
import com.badminimum.jafig.api.path.SchemaNodePath;
import com.badminimum.jafig.api.schema.NodeSchema;
import com.google.common.collect.ImmutableMap;

public class InMemoryConfigImpl
        extends AbstractConfig<Config.InMemory, ConfigSettings.InMemory>
        implements Config.InMemory {
    protected InMemoryConfigImpl(
            ImmutableMap<SchemaNodePath<? extends NodeSchema>, ? extends NodeSchema> structure ,
            ConfigSettings.InMemory settings
    ) {
        super( structure , settings );
    }
}