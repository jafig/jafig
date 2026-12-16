package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.ConfigSettings;
import com.badminimum.jafig.api.edit.EditTransaction;
import com.badminimum.jafig.api.exception.NotImplementedException;
import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.SchemaNodePath;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.Results;
import com.badminimum.jafig.api.result.issue.Issue;
import com.badminimum.jafig.api.schema.NodeSchema;
import com.badminimum.jafig.impl.schema.AbstractConfigSchema;
import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.NullMarked;
import java.util.function.Consumer;

@NullMarked
public abstract class AbstractConfig<C extends Config<C>, CS extends ConfigSettings>
        extends AbstractConfigSchema<CS>
        implements Config<C> {
    protected AbstractConfig( ImmutableMap<NodePath, ? extends NodeSchema> structure , CS settings ) {
        super( structure , settings );
    }

    @Override
    public <N extends NodeSchema> Result<N> node( SchemaNodePath<N> path ) {
        final NodeSchema node = this.structure.get( path );
        if ( node == null ) {
            return Results.failure( Issue.builder()
                                         .phase( Issue.Phase.OTHER )
                                         .kind( new Issue.Kind.NotFound() )
                                         .severity( Issue.Severity.ERROR )
                                         .nodePath( path )
                                         .build() );
        }

        if ( !node.selfTypeToken().equals( path.targetNodeType() ) ) {
            return Results.failure( Issue.builder()
                                         .phase( Issue.Phase.OTHER )
                                         .kind( new Issue.Kind.TypeMismatch( path.targetNodeType() ) )
                                         .severity( Issue.Severity.ERROR )
                                         .nodePath( path )
                                         .input( node.selfTypeToken() )
                                         .build() );
        }

        //noinspection unchecked
        return Results.success( ( N ) node );
    }

    @Override
    public Result<C> edit( Consumer<EditTransaction> transaction ) {
        return Results.failure( new NotImplementedException() );
    }
}