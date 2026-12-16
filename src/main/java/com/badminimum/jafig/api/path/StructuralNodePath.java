package com.badminimum.jafig.api.path;

import com.badminimum.jafig.api.exception.NodePathException;
import com.badminimum.jafig.impl.path.StructuralNodePathImpl;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;
import java.util.Collection;

@NullMarked
public non-sealed interface StructuralNodePath
        extends NodePath {
    static NodePaths.Creator<StructuralNodePath> creator() {
        //noinspection TypeMayBeWeakened
        return ( StructuralNodePath parent , ImmutableList<String> keys ) -> new StructuralNodePathImpl(
                ImmutableList.<String>builderWithExpectedSize( parent.keys().size() + keys.size() )
                             .addAll( parent.keys() )
                             .addAll( keys )
                             .build() );
    }

    default StructuralNodePath child( Collection<String> more ) throws NodePathException {
        return NodePaths.from( creator() , this , more );
    }

    default StructuralNodePath child( String... more ) throws NodePathException {
        return NodePaths.from( creator() , this , more );
    }

    default StructuralNodePath child( StructuralNodePath other ) {
        return NodePaths.from( creator() , this , other.keys() );
    }
}