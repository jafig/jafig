package com.badminimum.jafig.impl.result.issue;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.result.issue.Issue;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public record IssueImpl(Optional<NodePath> nodePath, Phase phase, Kind kind, Severity severity, String message,
                        Optional<Object> input, Optional<Location> location, Optional<Exception> cause)
        implements Issue {
    public IssueImpl(@Nullable NodePath nodePath, Phase phase, Kind kind, Severity severity, String message,
            @Nullable Object input, @Nullable Location location, @Nullable Exception cause) {
        this(Optional.ofNullable(nodePath),
                phase,
                kind,
                severity,
                message,
                Optional.ofNullable(input),
                Optional.ofNullable(location),
                Optional.ofNullable(cause));
    }

    @Override
    public Issue redacted() {
        return new IssueImpl(this.nodePath,
                this.phase,
                this.kind,
                this.severity,
                this.message,
                null,
                this.location,
                this.cause);
    }

    @Override
    public Issue withPath(NodePath path) {
        return new IssueImpl(Optional.of(path),
                this.phase,
                this.kind,
                this.severity,
                this.message,
                this.input,
                this.location,
                this.cause);
    }

    @Override
    public Issue withSeverity(Severity severity) {
        return new IssueImpl(this.nodePath,
                this.phase,
                this.kind,
                severity,
                this.message,
                this.input,
                this.location,
                this.cause);
    }

    @Override
    public Issue withFormattedMessage(String message) {
        return new IssueImpl(this.nodePath,
                this.phase,
                this.kind,
                this.severity,
                message,
                this.input,
                this.location,
                this.cause);
    }

    record LocationImpl(int line, int column) implements Location {
    }
}
