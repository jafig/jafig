package com.badminimum.jafig.api.edit;

import com.badminimum.jafig.api.path.NodePath;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface EditError {
    NodePath path();

    String message();
}
