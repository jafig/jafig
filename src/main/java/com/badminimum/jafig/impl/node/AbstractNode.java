package com.badminimum.jafig.impl.node;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.schema.NodeSchema;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract non-sealed class AbstractNode implements NodeSchema {
    protected final NodePath nodePath;

    public AbstractNode(NodePath nodePath) {
        this.nodePath = nodePath;
    }

    @Override
    public NodePath path() {
        return this.nodePath;
    }
}
