package com.badminimum.jafig.api.builder;

import com.badminimum.jafig.api.schema.GroupNode;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ListNodeBuilder<T> extends NodeBuilder {
    GroupNode.List build();
}