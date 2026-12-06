package com.badminimum.jafig.impl.result;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.StructuralNodePath;
import com.badminimum.jafig.api.result.Issue;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

@NullMarked
public record IssueImpl(@Nullable NodePath path, Severity severity, Kind kind, String formattedMessage,
                        @Nullable Throwable cause, @Nullable Object rejectedInput, @Nullable Location location)
        implements Issue {
    @Override
    public Issue withPath(@Nullable NodePath path) {
        return new IssueImpl(path,
                this.severity,
                this.kind,
                this.formattedMessage,
                this.cause,
                this.rejectedInput,
                this.location);
    }

    @Override
    public Issue withSeverity(Severity severity) {
        return new IssueImpl(this.path,
                severity,
                this.kind,
                this.formattedMessage,
                this.cause,
                this.rejectedInput,
                this.location);
    }

    @Override
    public Issue withFormattedMessage(String formattedMessage) {
        return new IssueImpl(this.path,
                this.severity,
                this.kind,
                formattedMessage,
                this.cause,
                this.rejectedInput,
                this.location);
    }

    @Override
    public Issue withCause(@Nullable Throwable cause) {
        return new IssueImpl(this.path,
                this.severity,
                this.kind,
                this.formattedMessage,
                cause,
                this.rejectedInput,
                this.location);
    }

    @Override
    public Issue withRejectedInput(@Nullable Object rejectedInput) {
        return new IssueImpl(this.path,
                this.severity,
                this.kind,
                this.formattedMessage,
                this.cause,
                rejectedInput,
                this.location);
    }

    @Override
    public Issue withLocation(@Nullable Location location) {
        return new IssueImpl(this.path,
                this.severity,
                this.kind,
                this.formattedMessage,
                this.cause,
                this.rejectedInput,
                location);
    }

    public Issue atPath(StructuralNodePath prefix) {
        Objects.requireNonNull(prefix, "prefix");
        if (this.path == null) {
            return this;
        }
        if (this.path.isRoot()) {
            return this.withPath(prefix);
        }
        return this.withPath(prefix.child(this.path.keys()));
    }

    @Override
    public Issue redacted() {
        return this.withRejectedInput(null);
    }

    @Override
    public boolean hasPath() {
        return this.path != null;
    }

    @Override
    public Optional<NodePath> pathOrEmpty() {
        return Optional.ofNullable(this.path);
    }

    @Override
    public String toString() {
        return "Issue[path=%s, severity=%s, kind=%s, formattedMessage=%s, cause=%s, location=%s]".formatted(this.path,
                this.severity,
                this.kind,
                this.formattedMessage,
                this.cause,
                this.location);
    }
}
