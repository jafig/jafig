package com.badminimum.jafig.api.path;

import com.badminimum.jafig.api.ValueNode;
import com.badminimum.jafig.impl.path.TypedNodePathImpl;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public non-sealed interface TypedNodePath<T extends @Nullable Object>
        extends NodePath, SchemaNodePath<ValueNode<T>> {
    static <T extends @Nullable Object> NodePaths.Creator<TypedNodePath<T>> creator(
            TypeToken<@NonNull T> typeToken
    ) {
        return ( StructuralNodePath parent , ImmutableList<String> keys ) -> new TypedNodePathImpl<>(
                typeToken ,
                                                                                                      parent.child(
                                                                                                                    keys )
                                                                                                            .keys()
        );
    }

    static <T extends @Nullable Object> TypedNodePath<T> of( NodePath path , TypeToken<@NonNull T> type ) {
        return NodePaths.from( creator( type ) , path.keys() );
    }

    TypeToken<@NonNull T> typeToken();
}