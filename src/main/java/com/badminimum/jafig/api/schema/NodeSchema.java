package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.impl.node.AbstractNode;

public sealed interface NodeSchema permits GroupNode, ValueNodeSchema, AbstractNode {
    NodePath path();
}
