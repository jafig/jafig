package com.badminimum.jafig.api.validator;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.TypedNodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.issue.Issue;
import com.badminimum.jafig.api.result.issue.IssueBuilder;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface ValidationContext<T extends @Nullable Object> {
    TypedNodePath<T> path();

    T value();

    <V> Result<V> value( TypedNodePath<V> other ); // get value of another node

    default IssueBuilder.RequiresKindAndSeverityAndMessageAndLocationAndCause issueBuilder() {
        return this.issueBuilderFor( this.path() ).input( this.value() );
    }

    default IssueBuilder.RequiresKindAndMessageAndLocationAndCause issueBuilder( Issue.Severity severity ) {
        return this.issueBuilderFor( this.path() , severity ).input( this.value() );
    }

    default IssueBuilder.RequiresKindAndSeverityAndMessageAndInputAndLocationAndCause issueBuilderFor( NodePath path ) {
        return Issue.builder().phase( Issue.Phase.VALIDATION ).nodePath( path );
    }

    default IssueBuilder.RequiresKindAndMessageAndInputAndLocationAndCause issueBuilderFor(
            NodePath path ,
            Issue.Severity severity
    ) {
        return Issue.builder().phase( Issue.Phase.VALIDATION ).severity( severity ).nodePath( path );
    }
}