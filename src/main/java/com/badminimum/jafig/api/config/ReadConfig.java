package com.badminimum.jafig.api.config;

import com.badminimum.jafig.api.config.failure.Failure;
import com.badminimum.jafig.api.config.node.path.NodePath;
import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.Nullable;

public interface ReadConfig {
    ImmutableMap<NodePath, NodeResult> structure();

    sealed interface NodeResult permits NodeResult.Absent, NodeResult.FailedSerialization, NodeResult.Value {
        record Value<T>(@Nullable T value) implements NodeResult {
        }

        record Absent() implements NodeResult {
        }

        record FailedSerialization(Failure.Serialization failure) implements NodeResult {
        }
    }
}
