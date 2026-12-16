package com.badminimum.jafig.api.validator;

import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.result.issue.Issue;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Arrays;
import java.util.Collection;
import java.util.regex.Pattern;

@NullMarked
public interface Validators {
    static <T extends @Nullable Object> Validator<T> empty() {
        return ( ValidationContext<T> ignored ) -> Results.empty();
    }

    static <T extends @Nullable Object> Validator<@Nullable T> notNull() {
        return ( ValidationContext<T> ctx ) -> {
            final var value = ctx.value();

            return ( value != null )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.MissingValue() )
                                         .formattedMessage( "Value is null" )
                                         .build() );
        };
    }

    static <T extends @Nullable Object & Comparable<? super T>> Validator<T> min( T minimum ) {
        return ( ValidationContext<T> ctx ) -> {
            final var value = ctx.value();

            return ( value.compareTo( minimum ) >= 0 )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.OutOfRange( minimum , "unbounded" ) )
                                         .formattedMessage( "%s must be at least %s".formatted( value , minimum ) )
                                         .build() );
        };
    }

    static <T extends @Nullable Object & Comparable<? super T>> Validator<T> max( T maximum ) {
        return ( ValidationContext<T> ctx ) -> {
            final var value = ctx.value();

            return ( value.compareTo( maximum ) <= 0 )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.OutOfRange( "unbounded" , maximum ) )
                                         .formattedMessage( "%s must be at most %s".formatted( value , maximum ) )
                                         .build() );
        };
    }

    static <T extends @Nullable Object & Comparable<? super T>> Validator<T> range( T min , T max ) {
        return ( ValidationContext<T> ctx ) -> {
            final var value = ctx.value();

            return ( ( value.compareTo( min ) >= 0 ) && ( value.compareTo( max ) <= 0 ) )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.OutOfRange( min , max ) )
                                         .formattedMessage(
                                                 "%s must be between %s and %s (inclusive)".formatted(
                                                         value , min ,
                                                         max
                                                 ) )
                                         .build() );
        };
    }

    static Validator<@Nullable String> notBlank() {
        return ( ValidationContext<@Nullable String> ctx ) -> {
            final var value = ctx.value();

            return ( ( value != null ) && !value.isBlank() )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.InvalidValue() )
                                         .formattedMessage( "Value must not be blank" )
                                         .build() );
        };
    }

    @SuppressWarnings("NonBooleanMethodNameMayNotStartWithQuestion")
    static Validator<@Nullable String> matches( Pattern pattern ) {
        return ( ValidationContext<@Nullable String> ctx ) -> {
            final var value = ctx.value();

            return ( ( value != null ) && pattern.matcher( value ).matches() )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.FormatMismatch( pattern.pattern() ) )
                                         .formattedMessage( "%s must match the pattern '%s'".formatted(
                                                 value ,
                                                 pattern.pattern()
                                         ) )
                                         .build() );
        };
    }

    @SafeVarargs
    static <T extends @Nullable Object> Validator<T> oneOf( T... items ) {
        return oneOf( Arrays.asList( items ) );
    }

    static <T extends @Nullable Object> Validator<T> oneOf( Collection<? extends T> items ) {
        return ( ValidationContext<T> ctx ) -> {
            final var value = ctx.value();

            return items.contains( value )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.InvalidValue() )
                                         .formattedMessage( "%s must be one of %s".formatted(
                                                 value , Arrays.toString(
                                                         items.toArray() )
                                         ) )
                                         .build() );
        };
    }

    @SafeVarargs
    static <T extends @Nullable Object> Validator<T> notIn( T... items ) {
        return notIn( Arrays.asList( items ) );
    }

    static <T extends @Nullable Object> Validator<T> notIn( Collection<? extends T> items ) {
        return ( ValidationContext<T> ctx ) -> {
            final var value = ctx.value();

            return !items.contains( value )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.InvalidValue() )
                                         .formattedMessage( "%s must not be one of %s".formatted(
                                                 value ,
                                                 Arrays.toString(
                                                         items.toArray() )
                                         ) )
                                         .build() );
        };
    }

    static <T extends @Nullable Object> Validator<@Nullable T @Nullable []> notEmptyArray() {
        return ( ValidationContext<T @Nullable []> ctx ) -> {
            final var value = ctx.value();

            return ( ( value != null ) && ( value.length != 0 ) )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.MissingValue() )
                                         .formattedMessage( "Array must not be empty" )
                                         .build() );
        };
    }

    static <C extends @Nullable Collection<?>> Validator<C> notEmpty() {
        return ( ValidationContext<C> ctx ) -> {
            final var value = ctx.value();

            return ( ( value != null ) && !value.isEmpty() )
                   ? Results.empty()
                   : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                         .kind( new Issue.Kind.MissingValue() )
                                         .formattedMessage( "Collection must not be empty" )
                                         .build() );
        };
    }
}