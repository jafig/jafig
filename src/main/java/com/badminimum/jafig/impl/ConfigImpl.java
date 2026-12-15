package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.ValueNode;
import com.badminimum.jafig.api.edit.EditTransaction;
import com.badminimum.jafig.api.exception.TypeException;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.schema.NodeSchema;
import com.google.common.collect.ImmutableMap;

import java.util.Optional;
import java.util.function.Consumer;

public abstract class ConfigImpl implements Config {
    private final ImmutableMap<NodePath, NodeSchema> structure;

    public ConfigImpl(ImmutableMap<NodePath, NodeSchema> structure) {
        this.structure = structure;
    }

    @Override
    public Optional<NodeSchema> node(NodePath nodePath) {
        final NodeSchema node = this.structure.get(nodePath);
        return Optional.ofNullable(node);
    }

    @Override
    public ImmutableMap<NodePath, NodeSchema> structure() {
        return this.structure;
    }

    @Override
    public <T> Optional<ValueNode<T>> node(TypedNodePath<T> typedNodePath) {
        return this.node((NodePath) typedNodePath).map((NodeSchema node) -> {
            if (!(node instanceof ValueNode<?> value)) {
                throw TypeException.NOT_RIGHT_NODE_KIND(ValueNode.class, node.getClass());
            }
            if (!value.path().typeToken().equals(typedNodePath.typeToken())) {
                throw TypeException.TYPES_DO_NOT_MATCH(typedNodePath.typeToken(), value.path().typeToken());
            }
            //noinspection unchecked
            return (ValueNode<T>) value;
        });
    }

    @Override
    public <T> Optional<T> get(TypedNodePath<T> typedNodePath) {
        return this.node(typedNodePath).flatMap(ValueNode::valueOrDefault);
    }

    @Override
    public Result<Config> edit(Consumer<EditTransaction> transactionConsumer) {
        return null;
    }

    @Override
    public Result<Config> tryEdit(Consumer<EditTransaction> transaction) {
        return null;
    }
}
