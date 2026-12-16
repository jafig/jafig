package com.badminimum.jafig.impl.path;

import com.badminimum.jafig.api.path.ListNodePath;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.schema.GroupNode;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ListNodePathImpl
        extends StructuralNodePathImpl
        implements ListNodePath {
    private final TypeToken<GroupNode.List> targetNodeType;

    public ListNodePathImpl( final ImmutableList<Element<? extends Object>> keys ) {
        super( keys );
        this.targetNodeType = new TypeToken<>() {};
    }

    @Override
    public NodePath at( final int index ) {
        final var builder = ImmutableList.<Element<?>>builderWithExpectedSize( this.keys.size() );
        builder.addAll( this.keys );
        builder.add( new Element.Index( index ) );
        final var editedKeys = builder.build();

        return null;
    }

    @Override
    public TypeToken<GroupNode.List> targetNodeType() {
        return this.targetNodeType;
    }
}