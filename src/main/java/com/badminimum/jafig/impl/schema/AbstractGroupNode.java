package com.badminimum.jafig.impl.schema;

import com.badminimum.jafig.api.path.ListNodePath;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.schema.GroupNode;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract sealed class AbstractGroupNode<P extends NodePath>
        extends AbstractNodeSchema<P>
        permits AbstractGroupNode.ListImpl {
    protected AbstractGroupNode( P path ) {
        super( path );
    }

    public static final class ListImpl
            extends AbstractGroupNode<ListNodePath>
            implements GroupNode.List {
        private final TypeToken<List> selfTypeToken = TypeToken.of( List.class );

        public ListImpl( ListNodePath path ) {
            super( path );
        }

        @Override
        public ListNodePath path() {
            return this.path;
        }

        @Override
        public TypeToken<List> selfTypeToken() {
            return this.selfTypeToken;
        }
    }
}