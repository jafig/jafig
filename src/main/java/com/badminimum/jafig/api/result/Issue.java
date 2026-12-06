package com.badminimum.jafig.api.result;

import com.badminimum.jafig.api.path.NodePath;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Issue {
    @Nullable NodePath path();

    Severity severity();

    Kind kind();

    String message();

    @Nullable Throwable cause();

    @Nullable Object rejectedInput();

    @Nullable Location location();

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
