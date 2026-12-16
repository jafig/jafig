package com.badminimum.jafig.api.result.issue;

import com.badminimum.jafig.api.exception.JafigException;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@NullMarked
public interface IssueHandlers {
    static IssueHandler ignore() {
        return ( Issue issue ) -> Optional.empty();
    }

    static IssueHandler asWarning() {
        return ( Issue issue ) -> Optional.of( issue.withSeverity( Issue.Severity.WARNING ) );
    }

    static IssueHandler asError() {
        return ( Issue issue ) -> Optional.of( issue.withSeverity( Issue.Severity.ERROR ) );
    }

    static IssueHandler keep() {
        return Optional::of;
    }

    static IssueHandler failFast() {
        return ( Issue issue ) -> {
            throw new JafigException.Unchecked( issue.toString() );
        };
    }

    static IssueHandler failFast( Supplier<? extends Exception> exceptionSupplier ) {
        return ( Issue issue ) -> {
            throw exceptionSupplier.get();
        };
    }

    static IssueHandler logging( Consumer<? super Issue> log , IssueHandler then ) {
        return ( Issue issue ) -> {
            log.accept( issue );
            return then.handle( issue );
        };
    }
}
