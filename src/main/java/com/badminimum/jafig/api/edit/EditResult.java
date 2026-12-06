package com.badminimum.jafig.api.edit;

import com.badminimum.jafig.api.Config;
import com.google.common.collect.ImmutableList;

public sealed interface EditResult permits EditResult.Conflict, EditResult.Invalid, EditResult.Success {
    record Success(Config snapshot) implements EditResult {
    }

    record Invalid(ImmutableList<EditError> errors) implements EditResult {
    }

    record Conflict(Config current) implements EditResult {
    }
}

