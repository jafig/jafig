package com.badminimum.jafig.api.path;

import com.badminimum.jafig.impl.path.StructuralNodePathImpl;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;
import java.util.Collection;

@NullMarked
public non-sealed interface StructuralNodePath
        extends NodePath {
    static NodePaths.Creator<StructuralNodePath> creator() {
        //noinspection TypeMayBeWeakened
        return ( StructuralNodePath parent , ImmutableList<Element<?>> keys ) -> new StructuralNodePathImpl(
                ImmutableList.<Element<?>>builderWithExpectedSize( parent.keys().size() + keys.size() )
                             .addAll( parent.keys() )
                             .addAll( keys )
                             .build() );
    }

    default StructuralNodePathImpl child( ImmutableList<Element<?>> keys ) {
        return NodePaths.from( creator() , this , keys );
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