package com.badminimum.jafig.api.result.issue;

import com.badminimum.jafig.annotation.builder.AfterSet;
import com.badminimum.jafig.annotation.builder.BuilderStyle;
import com.badminimum.jafig.annotation.builder.BuilderType;
import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.badminimum.jafig.annotation.builder.OptionalForBuild;
import com.badminimum.jafig.annotation.builder.RequiredForBuild;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.impl.result.issue.IssueBuilderImpl;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

@GenerateBuilder(type = BuilderType.REQUIRED_FIELDS, style = BuilderStyle.FLUENT, afterSet = AfterSet.HIDE)
@NullMarked
public interface Issue {
    static IssueBuilder builder() {
        return new IssueBuilderImpl();
    }

    @OptionalForBuild
    Optional<NodePath> nodePath();

    @RequiredForBuild
    Phase phase();

    @RequiredForBuild
    Kind kind();

    @RequiredForBuild
    Severity severity();

    @OptionalForBuild(name = "formattedMessage")
    String message();

    @OptionalForBuild
    Optional<Object> input();

    @OptionalForBuild
    Optional<Location> location();

    @OptionalForBuild
    Optional<Exception> cause();

    Issue redacted();

    Issue withPath( NodePath path );

    Issue withSeverity( Severity severity );

    Issue withFormattedMessage( String message );

    enum Phase {
        IO,
        PARSE,
        VALIDATION,
        SERIALIZATION,
        OTHER
    }

    enum Severity {
        WARNING,
        ERROR
    }

    sealed interface Kind
            permits Kind.Conflict, Kind.FormatMismatch, Kind.IOError, Kind.InvalidValue, Kind.MissingValue,
                    Kind.NotFound, Kind.Other, Kind.OutOfRange, Kind.PreviousResultFailed, Kind.PreviousResultHadErrors,
                    Kind.PreviousResultHadIssues, Kind.PreviousResultHadWarnings, Kind.TypeMismatch,
                    Kind.UnexpectedError, Kind.Unsupported {

        String code();

        record TypeMismatch( TypeToken<?> expected )
                implements Kind {
            @Override
            public String code() {
                return "TYPE MISMATCH";
            }
        }

        record MissingValue( )
                implements Kind {
            @Override
            public String code() {
                return "MISSING VALUE";
            }
        }

        record InvalidValue( )
                implements Kind {
            @Override
            public String code() {
                return "INVALID VALUE";
            }
        }

        record OutOfRange(
                Object min ,

                Object max
        )
                implements Kind {
            @Override
            public String code() {
                return "OUT OF RANGE";
            }
        }

        record FormatMismatch(
                @Nullable
                Object expected
        )
                implements Kind {
            @Override
            public String code() {
                return "FORMAT MISMATCH";
            }
        }

        record Conflict(
                @Nullable
                Object @Nullable ... fields
        )
                implements Kind {
            @Override
            public String code() {
                return "CONFLICT";
            }

            @Override
            public boolean equals( Object o ) {
                if ( this == o ) {
                    return true;
                }
                if ( !( o instanceof Conflict( var otherFields ) ) ) {
                    return false;
                }
                return Arrays.equals( this.fields , otherFields );
            }

            @Override
            public int hashCode() {
                return Objects.hash( this.code() , Arrays.hashCode( this.fields ) );
            }

            @Override
            public String toString() {
                return "Conflict[fields=" + Arrays.toString( this.fields ) + ']';
            }
        }

        record Unsupported( )
                implements Kind {
            @Override
            public String code() {
                return "UNSUPPORTED";
            }
        }

        record IOError( )
                implements Kind {
            @Override
            public String code() {
                return "IO ERROR";
            }
        }

        record UnexpectedError( )
                implements Kind {
            @Override
            public String code() {
                return "UNEXPECTED ERROR";
            }
        }

        record PreviousResultFailed( Result<?> result )
                implements Kind {
            @Override
            public String code() {
                return "PREVIOUS RESULT FAILED";
            }
        }

        record PreviousResultHadErrors( Result<?> result )
                implements Kind {
            @Override
            public String code() {
                return "PREVIOUS RESULT HAD ERRORS";
            }
        }

        record PreviousResultHadWarnings( Result<?> result )
                implements Kind {
            @Override
            public String code() {
                return "PREVIOUS RESULT HAD WARNINGS";
            }
        }

        record PreviousResultHadIssues( Result<?> result )
                implements Kind {
            @Override
            public String code() {
                return "PREVIOUS RESULT HAD ISSUES";
            }
        }

        record NotFound( )
                implements Kind {
            @Override
            public String code() {
                return "NOT FOUND";
            }
        }

        record Other( String code )
                implements Kind {}
    }

    interface Location {
        int line();

        int column();
    }
}