package com.badminimum.jafig.api.result;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.result.function.ThrowingFunction;
import com.badminimum.jafig.api.result.issue.Issue;
import com.badminimum.jafig.api.result.tuple.Pair;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

@NullMarked
public sealed interface Result<T extends @Nullable Object>
        permits Result.Success, Result.Failure {
    <R> Result<R> map( Function<? super T, ? extends R> transformer );

    <R> Result<R> flatMap( Function<? super T, Result<R>> transformer );

    Result<T> ensure( Predicate<? super T> predicate , Issue issue );

    Result<T> ensure( Predicate<? super T> predicate , Supplier<? extends Issue> issue );

    Result<Void> ignoreElement();

    <R> Result<R> coerce();

    Result<T> mapIssues( Function<Issue, Optional<Issue>> transformer );

    <U> Result<Pair<T, U>> combine( Result<? extends U> other );

    Result<T> all( Iterable<? extends T> iterable );

    Result<T> allFailFast( Iterable<? extends T> iterable );

    Result<T> withIssues( Issue... issues );

    Result<T> withIssues( Iterable<Issue> issues );

    Result<T> withIssuesFrom( Result<?> other );

    Result<T> withIssuesFromDistinct( Result<?> other );

    Result<T> recover( Function<? super ImmutableList<Issue>, ? extends T> recovery );

    Result<T> recoverWith( Function<? super ImmutableList<Issue>, ? extends Result<? extends T>> recovery );

    Result<T> recoverCatching( ThrowingFunction<? super ImmutableList<Issue>, ? extends T> recovery );

    Result<T> or( Supplier<? extends Result<? extends T>> fallback );

    Result<T> discardIssues();

    boolean isClean();

    boolean hasErrors();

    boolean hasWarnings();

    boolean hasKind( Issue.Kind kind );

    ImmutableList<Issue> issues();

    ImmutableList<Issue> errors();

    ImmutableList<Issue> warnings();

    ImmutableList<Issue> issuesAt( NodePath path );

    ImmutableList<Issue> issuesUnder( NodePath path );

    T getOrThrow();

    <X extends Throwable> T getOrThrow( Function<? super ImmutableList<Issue>, ? extends X> exceptionFactory ) throws X;

    T getOrDefault( T defaultValue );

    T getOrElse( Supplier<? extends T> supplier );

    <R> R fold(
            Function<? super Success<T>, ? extends R> onSuccess ,
            Function<? super Failure<T>, ? extends R> onFailure
    );

    Result<T> onSuccess( Consumer<? super T> action );

    Result<T> onFailure( Consumer<? super ImmutableList<Issue>> action );

    Result<T> onIssues( Consumer<? super ImmutableList<Issue>> action );

    Result<T> peek( Consumer<? super Result<T>> action );

    Result<T> accept( Consumer<? super T> action );

    Stream<T> stream();

    CompletableFuture<T> toCompletableFuture();

    non-sealed interface Success<T extends @Nullable Object>
            extends Result<T> {
        T value();
    }

    non-sealed interface Failure<T extends @Nullable Object>
            extends Result<T> {}

    // not thread safe
    interface Accumulator<T> {
        Accumulator<T> add( Result<?> result );

        Accumulator<T> add( Issue issue );

        Result<T> finish( T value );
    }
}