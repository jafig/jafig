package com.badminimum.jafig.api.validator;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.path.TypedNodePath;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

@NullMarked
public interface ValidationContext {
    NodePath path();

    void error(String message, Object... args);

    void error(NodePath at, String message, Object... args);

    <V> Optional<V> get(TypedNodePath<V> other);
}