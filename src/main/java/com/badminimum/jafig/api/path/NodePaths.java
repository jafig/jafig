package com.badminimum.jafig.api.path;

import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.result.issue.Issue;
import com.badminimum.jafig.api.result.tuple.Pair;
import com.badminimum.jafig.impl.path.StructuralNodePathImpl;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.Arrays;
import java.util.List;

@NullMarked
public interface NodePaths {
    StructuralNodePath ROOT = new StructuralNodePathImpl( ImmutableList.of() );

    static <P extends NodePath, K extends @Nullable Object> Result<P> from(
            Creator<P> creator ,
            @Nullable ImmutableList<NodePath.Element<? extends Object>> parentKeys ,
            K keys
    ) {
        final var normalizedKeysResult = normalize( keys );
        if ( normalizedKeysResult instanceof Result.Failure<ImmutableList<NodePath.Element<?>>> ) {
            final var result = Results.failure( Issue.builder()
                                                     .phase( Issue.Phase.VALIDATION )
                                                     .kind( new Issue.Kind.PreviousResultFailed(
                                                             normalizedKeysResult ) )
                                                     .severity( Issue.Severity.ERROR )
                                                     .build() );
            return Results.combine( result , normalizedKeysResult ).coerce();
        }

        //noinspection IncorrectFormatting
        final var normalizedKeys =
                ( ( Result.Success<ImmutableList<NodePath.Element<?>>> ) normalizedKeysResult ).value();
        if ( normalizedKeys == null ) {
            return Results.failure( Issue.builder()
                                         .phase( Issue.Phase.OTHER )
                                         .kind( new Issue.Kind.InvalidValue() )
                                         .severity( Issue.Severity.ERROR )
                                         .formattedMessage( "Normalized keys were null" )
                                         .build() );
        }

        var combined = normalizedKeys;

        if ( ( parentKeys != null ) && !parentKeys.isEmpty() ) {
            combined = ImmutableList.<NodePath.Element<? extends Object>>builderWithExpectedSize(
                    normalizedKeys.size() + parentKeys.size() ).addAll( parentKeys ).addAll( normalizedKeys ).build();
        }

        return creator.create( combined );
    }

    static <P extends NodePath, K extends @Nullable Object> Result<P> from( Creator<P> creator , K keys ) {
        return from( creator , null , keys );
    }

    static <P extends NodePath> Result<P> fromDotted( Creator<P> creator , StructuralNodePath parent , String dotted ) {
        return from( creator , parent.keys() , splitDotted( dotted ) );
    }

    static <P extends NodePath> Result<P> fromDotted(
            Creator<P> creator , ImmutableList<NodePath.Element<? extends Object>> parentKeys , String dotted ) {
        return from( creator , parentKeys , splitDotted( dotted ) );
    }

    static <P extends NodePath> Result<P> fromDotted( Creator<P> creator , String dotted ) {
        return from( creator , splitDotted( dotted ) );
    }

    private static List<String> splitDotted( String dotted ) {
        return Arrays.asList( dotted.split( "\\." , -1 ) );
    }

    @SuppressWarnings({ "unchecked" , "DataFlowIssue" })
    private static <K extends @Nullable Object> Result<ImmutableList<NodePath.Element<? extends Object>>> normalize(
            K keys
    ) {
        if ( keys == null ) {
            return Results.failure( Issue.builder()
                                         .phase( Issue.Phase.VALIDATION )
                                         .kind( new Issue.Kind.InvalidValue() )
                                         .severity( Issue.Severity.ERROR )
                                         .input( null )
                                         .formattedMessage( "Keys provided to NodePaths#normalize is null" )
                                         .build() );
        }

        var invalidKeys = 0;

        //noinspection IncorrectFormatting
        final ImmutableList<NodePath.Element<? extends Object>> converted =
                ( ImmutableList<NodePath.Element<?>> ) switch ( keys ) {
            case ImmutableList<?> immutableList -> {
                final var size = immutableList.size();
                var pathElements = 0;

                for ( final var item : immutableList ) {
                    //noinspection ConstantValue
                    if ( item == null ) {
                        continue;
                    }
                    if ( item instanceof NodePath.Element<?> ) {
                        pathElements++;
                    }
                }

                if ( pathElements != size ) {
                    invalidKeys += ( size - pathElements );
                    yield null;
                }
                yield immutableList;
            }
            case Iterable<?> iterable -> {
                final var res = checkIterable( iterable );
                invalidKeys += res.first();
                yield res.second();
            }
            case String[] stringArray -> {
                final var res = checkIterable( Arrays.asList( stringArray ) );
                invalidKeys += res.first();
                yield res.second();
            }
            default -> {
                invalidKeys++;
                yield null;
            }
        };

        if ( invalidKeys > 0 ) {
            return Results.failure( Issue.builder()
                                         .phase( Issue.Phase.VALIDATION )
                                         .kind( new Issue.Kind.InvalidValue() )
                                         .severity( Issue.Severity.ERROR )
                                         .input( keys )
                                         .formattedMessage(
                                                 "A key for a node path cannot be null or empty. (Contains " +
                                                 invalidKeys + " invalid keys)" )
                                         .build() );
        }

        return Results.success( converted );
    }

    @SuppressWarnings("NonBooleanMethodNameMayNotStartWithQuestion")
    private static Pair<Integer, @Nullable ImmutableList<NodePath.Element<? extends Object>>> checkIterable(
            Iterable<?> iterable
    ) {
        var invalidKeys = 0;
        var iterableSize = 0;
        for ( var key : iterable ) {
            iterableSize++;

            //noinspection ConditionCoveredByFurtherCondition
            if ( ( key == null ) || ( !( key instanceof NodePath.Element<?> ) && !( key instanceof String stringKey ) &&
                                      !( key instanceof Integer ) ) ||
                 ( ( key instanceof String stringKey ) && stringKey.isBlank() ) ) {
                invalidKeys++;
            }
        }
        if ( iterableSize == invalidKeys ) {
            return Pair.of( invalidKeys , null );
        }

        final var builder = ImmutableList.<NodePath.Element<? extends Object>>builderWithExpectedSize( iterableSize );
        for ( final var item : iterable ) {
            switch ( item ) {
                case NodePath.Element<?> element -> builder.add( element );
                case String key -> builder.add( new NodePath.Element.Key( key ) );
                case Integer index -> builder.add( new NodePath.Element.Index( index ) );
                default -> throw new IllegalStateException(
                        "A item that was already check transitioned from a %s, %s, %s or %s into %s".formatted(
                                NodePath.Element.Key.class.getCanonicalName() ,
                                NodePath.Element.Index.class.getCanonicalName() , String.class.getCanonicalName() ,
                                Integer.class.getCanonicalName() , item.getClass().getCanonicalName()
                        ) );
            }
        }
        return Pair.of( invalidKeys , builder.build() );
    }

    @FunctionalInterface
    interface Creator<P extends NodePath> {
        Result<P> create( ImmutableList<NodePath.Element<?>> keys );
    }
}