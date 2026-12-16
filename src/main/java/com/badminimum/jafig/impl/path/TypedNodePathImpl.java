package com.badminimum.jafig.impl.path;

import com.badminimum.jafig.api.ValueNode;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class TypedNodePathImpl<T>
        extends AbstractNodePath
        implements TypedNodePath<T> {
    private final TypeToken<T> type;
    private final TypeToken<ValueNode<T>> targetNodeType;

    public TypedNodePathImpl( TypeToken<T> typeToken , ImmutableList<String> keys ) {
        super( keys );
        this.type = typeToken;
        this.targetNodeType = new TypeToken<>() {};
    }

    @Override
    public TypeToken<T> typeToken() {
        return this.type;
    }

    @Override
    public TypeToken<ValueNode<T>> targetNodeType() {
        return this.targetNodeType;
    }
}