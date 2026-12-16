package com.badminimum.jafig.api.exception;

import com.badminimum.jafig.api.result.issue.Issue;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ResultException
        extends JafigException.Unchecked {
    private final ImmutableList<Issue> issues;

    public ResultException( ImmutableList<Issue> issues ) {
        throw new NotImplementedException();
    }

    public ImmutableList<Issue> issues() {
        return this.issues;
    }
}