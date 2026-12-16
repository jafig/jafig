package com.badminimum.jafig.impl.path;

import com.badminimum.jafig.api.ValueNode;
import com.badminimum.jafig.api.path.StructuralNodePath;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class TypedNodePathImpl<T extends @Nullable Object>
        extends AbstractNodePath
        implements TypedNodePath<T> {
    private final TypeToken<@NonNull T> type;
    private final TypeToken<ValueNode<T>> targetNodeType;

    public TypedNodePathImpl( TypeToken<@NonNull T> typeToken , ImmutableList<Element<?>> keys ) {
        super( keys );
        this.type = typeToken;
        this.targetNodeType = new TypeToken<>() {};
    }

    public static <T extends @Nullable Object> TypedNodePathImpl<T> withParent(
            TypeToken<@NonNull T> typeToken , StructuralNodePath parent , ImmutableList<Element<?>> keys ) {
        return new TypedNodePathImpl<>( typeToken , parent.child( keys ).keys() );
    }

    @Override
    public TypeToken<@NonNull T> typeToken() {
        return this.type;
    }

    @Override
    public TypeToken<ValueNode<T>> targetNodeType() {
        return this.targetNodeType;
    }
}