package com.badminimum.jafig.api;

import com.badminimum.jafig.api.edit.EditResult;
import com.badminimum.jafig.api.edit.EditTransaction;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.schema.ConfigSchema;
import com.badminimum.jafig.api.schema.NodeSchema;

import java.util.Optional;
import java.util.function.Consumer;

public interface Config extends ConfigSchema {
    @Override
    ConfigSettings settings();

    Optional<NodeSchema> node(NodePath nodePath);

    <T> Optional<ValueNode<T>> node(TypedNodePath<T> typedNodePath);

    <T> Optional<T> get(TypedNodePath<T> typedNodePath);

    Config edit(Consumer<EditTransaction> transactionConsumer);

    EditResult tryEdit(Consumer<EditTransaction> transaction);

    interface Persistent extends Config {
        @Override
        ConfigSettings.Persistent settings();
    }
}
