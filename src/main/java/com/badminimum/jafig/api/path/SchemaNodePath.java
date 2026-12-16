package com.badminimum.jafig.api.path;

import com.badminimum.jafig.api.schema.NodeSchema;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public non-sealed interface SchemaNodePath<N extends NodeSchema>
        extends NodePath {
    TypeToken<N> targetNodeType();
}