package com.badminimum.jafig.impl.schema;

import com.badminimum.jafig.api.path.SchemaNodePath;
import com.badminimum.jafig.api.schema.ConfigSchema;
import com.badminimum.jafig.api.schema.ConfigSchemaSettings;
import com.badminimum.jafig.api.schema.NodeSchema;
import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class AbstractConfigSchema<S extends ConfigSchemaSettings>
        implements ConfigSchema {
    protected final ImmutableMap<SchemaNodePath<? extends NodeSchema>, ? extends NodeSchema> structure;
    protected final S settings;

    protected AbstractConfigSchema(
            ImmutableMap<SchemaNodePath<? extends NodeSchema>, ? extends NodeSchema> structure , S settings ) {
        this.structure = structure;
        this.settings = settings;
    }

    @Override
    public ImmutableMap<SchemaNodePath<? extends NodeSchema>, ? extends NodeSchema> structure() {
        return this.structure;
    }

    @Override
    public S settings() {
        return this.settings;
    }
}