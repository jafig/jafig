package com.badminimum.jafig.api.schema;

import com.badminimum.jafig.api.path.ListNodePath;
import com.google.common.reflect.TypeToken;

public sealed interface GroupNode
        extends NodeSchema
        permits GroupNode.List {
    /// ```yaml
    /// names: # <- This is the ListNode
    /// - ...
    /// - ...
    /// ```
    non-sealed interface List
            extends GroupNode {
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