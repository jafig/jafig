package com.badminimum.jafig.api.edit;

import com.badminimum.jafig.api.ValueNode;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.schema.NodeSchema;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.function.Function;

@NullMarked
public interface EditTransaction {
    <T> EditTransaction set( TypedNodePath<T> path , @Nullable T value );

    default <T> EditTransaction set( ValueNode<T> node , @Nullable T value ) {
        return this.set( node.path() , value );
    }

    EditTransaction put( NodeSchema node );

    EditTransaction remove( NodePath path );

    default EditTransaction remove( NodeSchema node ) {
        return this.remove( node.path() );
    }

    EditTransaction move( NodePath from , NodePath to );

    default EditTransaction move( NodeSchema from , NodeSchema to ) {
        return this.move( from.path() , to.path() );
    }

    <T> EditTransaction update( TypedNodePath<T> path , Function<@Nullable T, @Nullable T> updateFunction );

    default <T> EditTransaction update( ValueNode<T> node , Function<@Nullable T, @Nullable T> updateFunction ) {
        return this.update( node.path() , updateFunction );
    }
}
