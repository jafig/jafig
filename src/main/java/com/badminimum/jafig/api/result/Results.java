package com.badminimum.jafig.api.result;

import com.badminimum.jafig.api.exception.NotImplementedException;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.result.Result.Accumulator;
import com.badminimum.jafig.api.result.Result.Failure;
import com.badminimum.jafig.api.result.Result.Success;
import com.badminimum.jafig.api.result.function.ThrowingRunnable;
import com.badminimum.jafig.api.result.function.ThrowingSupplier;
import com.badminimum.jafig.api.result.issue.Issue;
import com.badminimum.jafig.api.result.tuple.Pair;
import com.badminimum.jafig.api.result.tuple.Triple;
import com.badminimum.jafig.api.result.tuple.Tuple4;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@NullMarked
public interface Results {
    static <T> Success<T> success( T value ) {
        Objects.requireNonNull( value );
        throw new NotImplementedException();
    }

    static <T> Success<T> success( T value , Issue... issues ) {
        Objects.requireNonNull( value );
        Objects.requireNonNull( issues );
        throw new NotImplementedException();
    }

    @SuppressWarnings("JavaExistingMethodCanBeUsed")
    static <T> Success<T> success( T value , Iterable<Issue> issues ) {
        Objects.requireNonNull( value );
        Objects.requireNonNull( issues );
        issues.forEach( Objects::requireNonNull );
        throw new NotImplementedException();
    }

    static Success<Void> empty() {
        throw new NotImplementedException();
    }

    static Success<Void> empty( Issue... issues ) {
        Objects.requireNonNull( issues );
        throw new NotImplementedException();
    }

    static Success<Void> empty( Iterable<Issue> issues ) {
        Objects.requireNonNull( issues );
        issues.forEach( Objects::requireNonNull );
        throw new NotImplementedException();
    }

    static <T> Failure<T> failure( Issue... issues ) {
        Objects.requireNonNull( issues );
        throw new NotImplementedException();
    }

    @SuppressWarnings("JavaExistingMethodCanBeUsed")
    static <T> Failure<T> failure( Iterable<Issue> issues ) {
        Objects.requireNonNull( issues );
        issues.forEach( Objects::requireNonNull );
        throw new NotImplementedException();
    }

    static <T> Failure<T> failure( NodePath path , String formattedMessage ) {
        Objects.requireNonNull( path );
        Objects.requireNonNull( formattedMessage );
        throw new NotImplementedException();
    }

    static <T> Failure<T> failure( Exception exception ) {
        Objects.requireNonNull( exception );
        throw new NotImplementedException();
    }

    static <T> Failure<T> failure( NodePath path , Exception exception ) {
        Objects.requireNonNull( exception );
        throw new NotImplementedException();
    }

    static <T> Result<T> ofSupplier( ThrowingSupplier<T> supplier ) {
        Objects.requireNonNull( supplier );
        throw new NotImplementedException();
    }

    static Result<Void> ofRunnable( ThrowingRunnable runnable ) {
        Objects.requireNonNull( runnable );
        throw new NotImplementedException();
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    static <T> Result<T> fromOptional( Optional<T> optional , Supplier<Issue> issueSupplier ) {
        Objects.requireNonNull( optional );
        Objects.requireNonNull( issueSupplier );
        throw new NotImplementedException();
    }

    static <T> Result<T> ofNullable( @Nullable T value , Supplier<Issue> issueSupplier ) {
        Objects.requireNonNull( issueSupplier );
        throw new NotImplementedException();
    }

    static <T> Result<T> flatten( Result<? extends Result<? extends T>> nested ) {
        Objects.requireNonNull( nested );
        throw new NotImplementedException();
    }

    static <A, B> Result<Pair<A, B>> combine( Result<? extends A> a , Result<? extends B> b ) {
        Objects.requireNonNull( a );
        Objects.requireNonNull( b );
        throw new NotImplementedException();
    }

    static <A, B, C> Result<Triple<A, B, C>> combine(
            Result<? extends A> a , Result<? extends B> b ,
            Result<? extends C> c
    ) {
        Objects.requireNonNull( a );
        Objects.requireNonNull( b );
        Objects.requireNonNull( c );
        throw new NotImplementedException();
    }

    static <A, B, C, D> Result<Tuple4<A, B, C, D>> combine(
            Result<? extends A> a , Result<? extends B> b ,
            Result<? extends C> c , Result<? extends D> d
    ) {
        Objects.requireNonNull( a );
        Objects.requireNonNull( b );
        Objects.requireNonNull( c );
        Objects.requireNonNull( d );
        throw new NotImplementedException();
    }

    static <T, R> Result<ImmutableList<R>> traverse(
            Iterable<? extends T> iterable ,
            Function<? super T, ? extends Result<? extends R>> mapper
    ) {
        Objects.requireNonNull( iterable );
        Objects.requireNonNull( mapper );
        throw new NotImplementedException();
    }

    static <T, R> Result<ImmutableList<R>> traverseFailFast(
            Iterable<? extends T> iterable ,
            Function<? super T, ? extends Result<? extends R>> mapper
    ) {
        Objects.requireNonNull( iterable );
        Objects.requireNonNull( mapper );
        throw new NotImplementedException();
    }

    static ImmutableList<Issue> distinct( Iterable<? extends Issue> issues ) {
        Objects.requireNonNull( issues );
        issues.forEach( Objects::requireNonNull );
        throw new NotImplementedException();
    }

    static <T> Result<ImmutableList<T>> sequence( Iterable<? extends Result<? extends T>> results ) {
        Objects.requireNonNull( results );
        results.forEach( Objects::requireNonNull );
        throw new NotImplementedException();
    }

    static <T> Result<ImmutableList<T>> sequenceFailFast( Iterable<? extends Result<? extends T>> results ) {
        Objects.requireNonNull( results );
        results.forEach( Objects::requireNonNull );
        throw new NotImplementedException();
    }

    static Void getOrEmpty( Result<Void> result ) {
        Objects.requireNonNull( result );
        throw new NotImplementedException();
    }

    static <T> Accumulator<T> accumulator() {
        throw new NotImplementedException();
    }
}