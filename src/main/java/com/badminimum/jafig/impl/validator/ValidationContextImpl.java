package com.badminimum.jafig.impl.validator;

import com.badminimum.jafig.api.exception.NotImplementedException;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.validator.ValidationContext;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public record ValidationContextImpl<T extends @Nullable Object>(
        TypedNodePath<T> path ,

        @Nullable
        T value
)
        implements ValidationContext<T> {
    @Override
    public <V> Result<V> value( TypedNodePath<V> other ) {
        return Results.failure( new NotImplementedException() );
    }
}