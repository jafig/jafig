package com.badminimum.jafig.impl.path;

import com.badminimum.jafig.api.path.StructuralNodePath;
import com.google.common.collect.ImmutableList;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class StructuralNodePathImpl
        extends AbstractNodePath
        implements StructuralNodePath {
    public StructuralNodePathImpl( ImmutableList<Element<?>> keys ) {
        super( keys );
    }
}