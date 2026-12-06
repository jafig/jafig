package com.badminimum.jafig.api.builder;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.impl.node.value.ValueNodeBuilderImpl;
import com.google.common.reflect.TypeToken;

public interface Nodes {
    static <T> ValueNodeBuilder<T> value(NodePath nodePath, TypeToken<T> typeToken) {
        return new ValueNodeBuilderImpl<>(nodePath, typeToken);
    }
}