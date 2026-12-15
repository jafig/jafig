package com.badminimum.jafig.api.storage;

import com.badminimum.jafig.api.path.NodePath;
import com.badminimum.jafig.api.result.Result;
import com.google.common.collect.ImmutableMap;

public interface ReadConfig {
    ImmutableMap<NodePath, Result<?>> structure();
}
