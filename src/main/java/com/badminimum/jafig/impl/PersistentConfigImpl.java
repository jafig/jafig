package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.ConfigSettings;
import com.badminimum.jafig.api.exception.NotImplementedException;
import com.badminimum.jafig.api.path.SchemaNodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.schema.NodeSchema;
import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PersistentConfigImpl
        extends AbstractConfig<Config.Persistent, ConfigSettings.Persistent>
        implements Config.Persistent {
    protected PersistentConfigImpl(
            ImmutableMap<SchemaNodePath<? extends NodeSchema>, ? extends NodeSchema> structure ,
            ConfigSettings.Persistent settings
    ) {
        super( structure , settings );
    }

    @Override
    public Result<Void> save() {
        return Results.failure( new NotImplementedException() );
    }
}