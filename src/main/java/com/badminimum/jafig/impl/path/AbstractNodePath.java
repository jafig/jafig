package com.badminimum.jafig.impl.path;

import com.badminimum.jafig.api.exception.TypeException;
import com.badminimum.jafig.api.path.NodePath;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterators;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

@NullMarked
public abstract non-sealed class AbstractNodePath
        implements NodePath {
    protected final ImmutableList<Element<?>> keys;
    private @Nullable String toString;

    protected AbstractNodePath( ImmutableList<Element<?>> keys ) {
        this.keys = keys;
    }

    public AbstractNodePath( Collection<Object> keys ) {
        this( keys.iterator() , keys.size() );
    }

    public AbstractNodePath( Object[] keys ) {
        this( Arrays.asList( keys ).iterator() , keys.length );
    }

    public AbstractNodePath( Iterator<Object> keys ) {
        this( keys , Iterators.size( keys ) );
    }

    public AbstractNodePath( Iterator<Object> keys , int size ) {
        final var builder = ImmutableList.<Element<?>>builderWithExpectedSize( size );

        var nullKeys = 0;
        Set<String> unsupportedTypeKeys = null;

        while ( keys.hasNext() ) {
            final var key = keys.next();

            //noinspection ConstantValue
            if ( key == null ) {
                nullKeys++;
                continue;
            }

            switch ( key ) {
                case Element<?> elementKey -> builder.add( elementKey );
                case String stringKey -> builder.add( new Element.Key( stringKey ) );
                case Integer integerKey -> builder.add( new Element.Index( integerKey ) );
                default -> {
                    if ( unsupportedTypeKeys == null ) {
                        unsupportedTypeKeys = new HashSet<>();
                    }

                    unsupportedTypeKeys.add( key.getClass().getCanonicalName() );
                }
            }
        }

        //noinspection ConstantValue,ConstantExpression
        if ( ( nullKeys > 0 ) && ( unsupportedTypeKeys != null ) ) {
            final var sb = new StringBuilder();
            sb.append( "Expected 0 keys that are null, received " )
              .append( nullKeys )
              .append( "keys that are null." )
              .append( System.lineSeparator() )
              .append( "Expected the keys being either " )
              .append( Element.Key.class.getCanonicalName() )
              .append( ", " )
              .append( Element.Index.class.getCanonicalName() )
              .append( ", " )
              .append( String.class.getCanonicalName() )
              .append( " or " )
              .append( Integer.class.getCanonicalName() )
              .append( " but received " )
              .append( unsupportedTypeKeys.size() )
              .append( " with different types:" )
              .append( System.lineSeparator() );

            unsupportedTypeKeys.forEach( ( String unsupportedType ) -> sb.append( unsupportedType ).append( ", " ) );

            throw new TypeException( sb.toString() );
        }

        this.keys = builder.build();
    }

    @Override
    public ImmutableList<Element<?>> keys() {
        return this.keys;
    }

    @Override
    public int hashCode() {
        return this.keys.hashCode();
    }

    @Override
    public boolean equals( @Nullable Object other ) {
        return ( this == other ) || ( ( other instanceof NodePath path ) && this.keys.equals( path.keys() ) );
    }

    @Override
    public String toString() {
        if ( this.toString == null ) {
            if ( this.isRoot() ) {
                this.toString = "";
                return this.toString;
            }

            final var sb = new StringBuilder();
            sb.append( this.getClass().getSimpleName() ).append( '[' );

            if ( this.keys.size() == 1 ) {
                sb.append( this.keys.getFirst() );
            } else {
                final var lastItem = this.keys.size() - 1;
                for ( var i = 0 ; i <= lastItem ; i++ ) {
                    sb.append( this.keys.get( i ) );
                    if ( i < lastItem ) {
                        sb.append( ", " );
                    }
                }
                sb.append( this.keys.get( lastItem ) );
            }

            sb.append( ']' );
            this.toString = sb.toString();
        }

        return this.toString;
    }
}