package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.annotation.builder.AfterSet;
import com.badminimum.jafig.annotation.builder.BuilderType;
import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.badminimum.jafig.annotation.builder.RequiredForBuild;
import com.badminimum.jafig.api.path.ListNodePath;
import com.badminimum.jafig.impl.schema.ListNodeBuilderImpl;
import com.google.common.reflect.TypeToken;

public sealed interface GroupNode
        extends NodeSchema
        permits GroupNode.List {
    /// ```yaml
    /// names: # <- This is the ListNode
    /// - ...
    /// - ...
    /// ```
    @GenerateBuilder(name = "ListNodeBuilder", type = BuilderType.REQUIRED_FIELDS, afterSet = AfterSet.HIDE)
    non-sealed interface List
            extends GroupNode {
        static ListNodeBuilder builder() {
            return new ListNodeBuilderImpl();
        }

        @RequiredForBuild
        @Override
        ListNodePath path();

        @Override
        TypeToken<List> selfTypeToken();
    }

    /// ```yaml
    /// database: # <- This is the ObjectNode
    ///   host: ...
    ///   port: ...
    /// ```
    /// This interface doesn't exist since it is the default, if a GroupNode.List exists at a specific NodePath then
    /// it's a list, otherwise an object.
    /// <br />
    /// non-sealed interface ObjectNode extends GroupNode { }
}