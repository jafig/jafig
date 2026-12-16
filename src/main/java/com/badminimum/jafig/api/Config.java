package com.badminimum.jafig.api;

import com.badminimum.jafig.api.edit.EditTransaction;
import com.badminimum.jafig.api.path.SchemaNodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.schema.ConfigSchema;
import com.badminimum.jafig.api.schema.NodeSchema;
import org.jspecify.annotations.NullMarked;
import java.util.function.Consumer;

@NullMarked
public interface Config<C extends Config<C>>
        extends ConfigSchema {
    @Override
    ConfigSettings settings();

    <N extends NodeSchema> Result<N> node( SchemaNodePath<N> path );

    Result<C> edit( Consumer<EditTransaction> transaction );

    interface InMemory
            extends Config<InMemory> {
        @Override
        ConfigSettings.InMemory settings();
    }

    interface Persistent
            extends Config<Persistent> {
        @Override
        ConfigSettings.Persistent settings();

        Result<Void> save();
    }
}