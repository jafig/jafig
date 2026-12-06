package com.badminimum.jafig.impl.result;

import com.badminimum.jafig.api.result.Issue;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.ResultAccumulator;
import com.badminimum.jafig.api.result.Results;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

@NullMarked
public final class ResultAccumulatorImpl<T> implements ResultAccumulator<T> {
    private final Collection<Issue> issues = new ArrayList<>();
    private boolean failed;

    @Override
    public ResultAccumulator<T> add(Result<?> result) {
        for (var issue : result.issues()) {
            this.add(issue);
        }
        return this;
    }

    @Override
    public ResultAccumulator<T> add(Issue issue) {
        Objects.requireNonNull(issue, "issue");
        this.issues.add(issue);
        if (issue.severity() == Issue.Severity.ERROR) {
            this.failed = true;
        }
        return this;
    }

    @Override
    public Result<T> finish(T value) {
        final var snapshot = ImmutableList.copyOf(this.issues);
        return this.failed ? Results.failure(snapshot) : Results.success(value);
    }
}
