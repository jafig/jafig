package com.badminimum.jafig.impl.utils.typetoken;

import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.result.issue.Issue;
import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

@NullMarked
public final class TypeTokenUtils {
    private TypeTokenUtils() {
    }

    /**
     Checks whether {@code typeToken} represents a non-generic class (or array of non-generic classes).
     */
    public static boolean isSimpleTypeToken( TypeToken<?> typeToken ) {
        final Type type = typeToken.getType();
        if ( !( type instanceof Class<?> clazz ) ) {
            return false;
        }

        Class<?> leafType = clazz;
        while ( leafType.isArray() ) {
            leafType = leafType.getComponentType();
        }

        return leafType.getTypeParameters().length == 0;
    }

    /**
     Ensures {@code typeToken} is a simple type token (guarding against raw generic classes
     passed where a parameterized {@link TypeToken} is expected).
     */
    public static Result<TypeToken<?>> ensureSimpleTypeToken( Class<?> sourceClass , TypeToken<?> typeToken ) {
        if ( isSimpleTypeToken( typeToken ) ) {
            return Results.success( typeToken );
        }

        final Issue issue = Issue.builder()
                                 .phase( Issue.Phase.VALIDATION )
                                 .kind( new Issue.Kind.TypeMismatch( TypeToken.of( sourceClass ) ) )
                                 .severity( Issue.Severity.ERROR )
                                 .nodePath( null )
                                 .formattedMessage( "Class " + sourceClass.getName() +
                                                    " was used in place of a parameterized TypeToken for " + typeToken )
                                 .input( typeToken )
                                 .location( null )
                                 .cause( null )
                                 .build();

        return Results.failure( issue );
    }

    /**
     Validates that {@code value} conforms to {@code typeToken}.
     */
    public static Result<Boolean> validateType( @Nullable Object value , TypeToken<?> typeToken ) {
        return TypeTokenTypeComparer.checkType( value , typeToken );
    }

    /**
     Checks whether {@code candidate} is assignable to both {@code rawType} and {@code requiredSupertype},
     while {@code rawType} is itself a subtype of {@code requiredSupertype}.
     */
    public static boolean isAssignableWithin( Class<?> requiredSupertype , Class<?> rawType , Class<?> candidate ) {
        return requiredSupertype.isAssignableFrom( rawType ) && requiredSupertype.isAssignableFrom( candidate ) &&
               rawType.isAssignableFrom( candidate );
    }

    /**
     Resolves all declared type parameters of {@code typeToken}'s raw type into concrete {@link TypeToken}s.
     */
    @SuppressWarnings("IncorrectFormatting")
    public static Result<ImmutableList<TypeToken<?>>> resolveTypeArguments( TypeToken<?> typeToken ) {
        return Results.ofSupplier( () -> {
            final TypeVariable<?>[] typeParameters = typeToken.getRawType().getTypeParameters();
            final ImmutableList.Builder<TypeToken<?>> builder = ImmutableList.builderWithExpectedSize(
                    typeParameters.length );
            for ( TypeVariable<?> typeParameter : typeParameters ) {
                builder.add( typeToken.resolveType( typeParameter ) );
            }
            return builder.build();
        } );
    }
}