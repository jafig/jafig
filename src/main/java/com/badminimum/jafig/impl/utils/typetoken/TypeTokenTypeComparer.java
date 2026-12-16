package com.badminimum.jafig.impl.utils.typetoken;

import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.result.issue.Issue;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Map;

@NullMarked
final class TypeTokenTypeComparer {
    private TypeTokenTypeComparer() {
    }

    static Result<Boolean> checkType( @Nullable Object value , TypeToken<?> typeToken ) {
        if ( value == null ) {
            return Results.success( false );
        }

        return Results.ofSupplier( () -> {
            final Class<?> rawType = typeToken.getRawType();
            if ( !rawType.isInstance( value ) ) {
                return false;
            }

            final Class<?> valueClass = value.getClass();
            if ( valueClass.isArray() ) {
                return checkArray( value , typeToken ).getOrDefault( false );
            }
            if ( TypeTokenUtils.isAssignableWithin( Collection.class , rawType , valueClass ) ) {
                return checkCollection( ( Collection<?> ) value , typeToken ).getOrDefault( false );
            }
            if ( TypeTokenUtils.isAssignableWithin( Map.class , rawType , valueClass ) ) {
                return checkMap( ( Map<?, ?> ) value , typeToken ).getOrDefault( false );
            }

            return true;
        } );
    }

    private static Result<Boolean> checkArray( Object array , TypeToken<?> typeToken ) {
        final TypeToken<?> componentToken = typeToken.getComponentType();
        if ( componentToken == null ) {
            return Results.success( true );
        }

        final int length = Array.getLength( array );
        for ( int i = 0 ; i < length ; i++ ) {
            final Object element = Array.get( array , i );
            final Result<Boolean> elementCheck = checkType( element , componentToken );
            if ( elementCheck.hasErrors() || !elementCheck.getOrDefault( false ) ) {
                return elementCheck.map( ok -> false );
            }
        }
        return Results.success( true );
    }

    private static Result<Boolean> checkCollection( Collection<?> collection , TypeToken<?> typeToken ) {
        if ( collection.isEmpty() ) {
            return Results.success( true );
        }

        final Result<ImmutableList<TypeToken<?>>> argsResult = TypeTokenUtils.resolveTypeArguments( typeToken );
        if ( argsResult.hasErrors() ) {
            return Results.failure( argsResult.issues() );
        }

        final ImmutableList<TypeToken<?>> args = argsResult.getOrDefault( ImmutableList.of() );
        if ( args.isEmpty() ) {
            return Results.success( true );
        }

        final TypeToken<?> elementToken = args.get( 0 );
        for ( Object element : collection ) {
            final Result<Boolean> elementCheck = checkType( element , elementToken );
            if ( elementCheck.hasErrors() || !elementCheck.getOrDefault( false ) ) {
                return elementCheck.map( ok -> false );
            }
        }
        return Results.success( true );
    }

    private static Result<Boolean> checkMap( Map<?, ?> map , TypeToken<?> typeToken ) {
        if ( map.isEmpty() ) {
            return Results.success( true );
        }

        final Result<ImmutableList<TypeToken<?>>> argsResult = TypeTokenUtils.resolveTypeArguments( typeToken );
        if ( argsResult.hasErrors() ) {
            return Results.failure( argsResult.issues() );
        }

        final ImmutableList<TypeToken<?>> args = argsResult.getOrDefault( ImmutableList.of() );
        if ( args.size() < 2 ) {
            final Issue issue = Issue.builder()
                                     .phase( Issue.Phase.VALIDATION )
                                     .kind( new Issue.Kind.InvalidValue() )
                                     .severity( Issue.Severity.WARNING )
                                     .nodePath( null )
                                     .formattedMessage(
                                             "Expected at least 2 generic type arguments for Map token: " + typeToken )
                                     .input( typeToken )
                                     .location( null )
                                     .cause( null )
                                     .build();
            return Results.failure( issue );
        }

        final TypeToken<?> keyToken = args.get( 0 );
        final TypeToken<?> valueToken = args.get( 1 );

        for ( Map.Entry<?, ?> entry : map.entrySet() ) {
            final Result<Boolean> keyCheck = checkType( entry.getKey() , keyToken );
            if ( keyCheck.hasErrors() || !keyCheck.getOrDefault( false ) ) {
                return keyCheck.map( ok -> false );
            }

            final Result<Boolean> valueCheck = checkType( entry.getValue() , valueToken );
            if ( valueCheck.hasErrors() || !valueCheck.getOrDefault( false ) ) {
                return valueCheck.map( ok -> false );
            }
        }
        return Results.success( true );
    }
}