package com.badminimum.jafig.api;

import com.badminimum.jafig.api.edit.EditTransaction;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.schema.ConfigSchema;
import com.badminimum.jafig.api.schema.NodeSchema;

import java.util.function.Consumer;

public interface Config<C extends Config> extends ConfigSchema {
    @Override
    ConfigSettings settings();

    Result<NodeSchema> node(NodePath nodePath);

    <T> Result<ValueNode<T>> node(TypedNodePath<T> typedNodePath);

    <T> Result<T> get(TypedNodePath<T> typedNodePath);

    Result<C> edit(Consumer<EditTransaction> transaction);

    interface InMemory extends Config<InMemory> {
        @Override
        ConfigSettings.InMemory settings();
    }

    interface Persistent extends Config<Persistent> {
        @Override
        ConfigSettings.Persistent settings();
    }
}
