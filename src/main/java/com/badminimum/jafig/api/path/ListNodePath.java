package com.badminimum.jafig.api.path;

import com.badminimum.jafig.api.schema.GroupNode;

public interface ListNodePath
        extends StructuralNodePath, SchemaNodePath<GroupNode.List> {
    NodePath at( int index );
}