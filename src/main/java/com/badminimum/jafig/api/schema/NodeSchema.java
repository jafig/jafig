package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.impl.schema.AbstractNodeSchema;
import com.google.common.reflect.TypeToken;

public sealed interface NodeSchema
        permits GroupNode, ValueNodeSchema, AbstractNodeSchema {
    NodePath path();

    TypeToken<? extends NodeSchema> selfTypeToken();
}