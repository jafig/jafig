package com.badminimum.jafig.impl.edit;

import com.badminimum.jafig.api.edit.EditError;
import com.badminimum.jafig.api.path.NodePath;

public record EditErrorImpl(NodePath path, String message) implements EditError {
}
