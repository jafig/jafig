package com.badminimum.jafig.impl.schema;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.schema.NodeSchema;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public abstract sealed class AbstractNodeSchema<P extends NodePath>
        implements NodeSchema
        permits AbstractValueNodeSchema, AbstractGroupNode {
    protected final P path;
    private @Nullable String toString;

    protected AbstractNodeSchema( P path ) {
        this.path = path;
    }

    @Override
    public P path() {
        return this.path;
    }

    @Override
    public String toString() {
        String result = this.toString;
        if ( result == null ) {
            result = "AbstractNodeSchema{" + "path=" + this.path + '}';
            this.toString = result;
        }
        return result;
    }
}