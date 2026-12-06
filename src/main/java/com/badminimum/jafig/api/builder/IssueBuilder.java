package com.badminimum.jafig.api.builder;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.result.Issue;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface IssueBuilder {
    IssueBuilder path(NodePath path);

    IssueBuilder severity(Issue.Severity severity);

    IssueBuilder kind(Issue.Kind kind);

    IssueBuilder message(String formattedMessage);

    IssueBuilder cause(Throwable cause);

    IssueBuilder rejectedInput(@Nullable Object rejectedInput);

    IssueBuilder location(Issue.Location location);

    Issue build();
}
