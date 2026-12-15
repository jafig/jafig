package com.badminimum.jafig.api.result;

import com.badminimum.jafig.annotation.builder.*;
import com.badminimum.jafig.api.exception.NotImplementedException;
import com.badminimum.jafig.api.path.NodePath;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

@GenerateBuilder(type = BuilderType.REQUIRED_FIELDS, style = BuilderStyle.FLUENT, afterSet = AfterSet.HIDE)
@NullMarked
public interface Issue {
    static IssueBuilder builder() {
        throw new NotImplementedException();
    }

    @OptionalForBuild
    Optional<NodePath> nodePath();

    @RequiredForBuild
    Severity severity();

    @RequiredForBuild
    Kind kind();

    @RequiredForBuild(name = "formattedMessage")
    String message();

    @OptionalForBuild
    Optional<Object> input();

    @OptionalForBuild
    Optional<Location> location();

    @OptionalForBuild
    Optional<Exception> cause();

    Optional<Issue> previous();

    Issue redacted();

    Issue atPath(NodePath path); // Re-routes path: Appends path to current one or replaces it if current one is ROOT

    Issue withPath(NodePath path);

    Issue withSeverity(Severity severity);

    Issue withFormattedMessage(String message);

    enum Severity {
        WARNING,
        ERROR

    }

    enum Kind {
        VALIDATION,
        SERIALIZATION,
        STRUCTURE,
        TYPE,
        IO,
        PARSE,
        ENV,
        CONFLICT,
        EXCEPTION,
        OTHER

    }

    interface Location {
        int line();

        int column();
    }
}
