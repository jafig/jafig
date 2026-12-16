package com.badminimum.jafig.api.validator;

import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.result.issue.Issue;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.function.Predicate;

@FunctionalInterface
@NullMarked
public interface Validator<T extends @Nullable Object> {
    static <T extends @Nullable Object> Validator<T> of( Predicate<? super T> predicate , String message ) {
        return ( ValidationContext<T> ctx ) -> predicate.test( ctx.value() )
                                               ? Results.empty()
                                               : Results.failure( ctx.issueBuilder( Issue.Severity.ERROR )
                                                                     .kind( new Issue.Kind.InvalidValue() )
                                                                     .formattedMessage( message )
                                                                     .build() );
    }

    default Validator<T> and( Validator<T> other ) {
        return ( ValidationContext<T> ctx ) -> {
            final var resThis = this.validate( ctx );
            final var resOther = other.validate( ctx );
            return Results.combine( resThis , resOther ).ignoreElement();
        };
    }

    Result<Void> validate( ValidationContext<T> context );
}
