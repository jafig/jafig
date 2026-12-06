package com.badminimum.jafig.api.edit;

import com.badminimum.jafig.api.path.NodePath;

public record EditError(NodePath path, String message) {
}
