package com.badminimum.jafig.impl.result.issue;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.result.issue.Issue;
import com.badminimum.jafig.api.result.issue.IssueBuilder;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class IssueBuilderImpl
        implements IssueBuilder.Handler {
    private @Nullable NodePath nodePath;
    private Issue.@Nullable Phase phase;
    private Issue.@Nullable Kind kind;
    private Issue.@Nullable Severity severity;
    private @Nullable String formattedMessage;
    private @Nullable Object input;
    private Issue.@Nullable Location location;
    private @Nullable Exception cause;

    @Override
    public Handler nodePath( @Nullable NodePath nodePath ) {
        this.nodePath = nodePath;
        return this;
    }

    @Override
    public Handler phase( Issue.Phase phase ) {
        this.phase = phase;
        return this;
    }

    @Override
    public Handler kind( Issue.Kind kind ) {
        this.kind = kind;
        return this;
    }

    @Override
    public Handler severity( Issue.Severity severity ) {
        this.severity = severity;
        return this;
    }

    @Override
    public Handler formattedMessage( String formattedMessage ) {
        this.formattedMessage = formattedMessage;
        return this;
    }

    @Override
    public Handler input( @Nullable Object input ) {
        this.input = input;
        return this;
    }

    @Override
    public Handler location( Issue.@Nullable Location location ) {
        this.location = location;
        return this;
    }

    @Override
    public Handler cause( @Nullable Exception cause ) {
        this.cause = cause;
        return this;
    }

    @Override
    public Issue build() {
        return new IssueImpl(
                this.nodePath , this.phase , this.kind , this.severity , this.formattedMessage , this.input ,
                this.location , this.cause
        );
    }
}