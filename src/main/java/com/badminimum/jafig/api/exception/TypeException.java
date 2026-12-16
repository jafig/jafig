package com.badminimum.jafig.api.exception;

import org.jspecify.annotations.NullMarked;
import java.util.Objects;

@SuppressWarnings("unused")
@NullMarked
public class TypeException
        extends JafigException.Unchecked {
    public TypeException( String message , Object... args ) {
        super( String.format( Objects.requireNonNull( message ) , Objects.requireNonNull( args ) ) );
    }
}