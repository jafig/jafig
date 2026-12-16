package com.badminimum.jafig.impl.schema;

import com.badminimum.jafig.api.path.ListNodePath;
import com.badminimum.jafig.api.schema.GroupNode;
import com.badminimum.jafig.api.schema.ListNodeBuilder;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class ListNodeBuilderImpl
        implements ListNodeBuilder.Handler {
    private @Nullable ListNodePath path;

    @Override
    public Handler path( final ListNodePath path ) {
        this.path = path;
        return this;
    }

    @SuppressWarnings("DataFlowIssue")
    @Override
    public GroupNode.List build() {
        return new AbstractGroupNode.ListImpl( this.path );
    }
}