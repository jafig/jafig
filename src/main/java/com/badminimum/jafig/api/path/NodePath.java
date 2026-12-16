package com.badminimum.jafig.api.path;

import com.badminimum.jafig.impl.path.AbstractNodePath;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;

@NullMarked
public sealed interface NodePath
        permits SchemaNodePath, StructuralNodePath, TypedNodePath, AbstractNodePath {
    ImmutableList<Element<? extends Object>> keys();

    default Optional<StructuralNodePath> parent() {
        return this.isRoot()
               ? Optional.empty()
               : Optional.of(
                       NodePaths.from( StructuralNodePath.creator() , this.keys().subList( 0 , this.depth() - 1 ) ) );
    }

    default boolean isRoot() {
        return this.keys().isEmpty();
    }

    default int depth() {
        return this.keys().size();
    }

    default Optional<String> name() {
        return this.isRoot()
               ? Optional.empty()
               : Optional.of( this.keys().getLast() );
    }

    sealed interface Element<T>
            permits Element.Index, Element.Key {
        T value();

        TypeToken<T> typeToken();

        record Key( String value )
                implements Element<String> {
            private static final TypeToken<String> TYPE_TOKEN = TypeToken.of( String.class );

            @Override
            public TypeToken<String> typeToken() {
                return TYPE_TOKEN;
            }
        }

        record Index( Integer value )
                implements Element<Integer> {
            private static final TypeToken<Integer> TYPE_TOKEN = TypeToken.of( Integer.class );

            @Override
            public TypeToken<Integer> typeToken() {
                return TYPE_TOKEN;
            }
        }
    }
}