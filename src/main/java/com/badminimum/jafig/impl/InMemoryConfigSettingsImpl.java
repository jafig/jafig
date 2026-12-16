package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.ConfigSettings;
import com.badminimum.jafig.api.result.issue.IssueHandler;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.google.common.collect.ImmutableMap;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class InMemoryConfigSettingsImpl
        extends AbstractConfigSettings
        implements ConfigSettings.InMemory {
    private final IssueHandler validationIssueHandler;
    private final IssueHandler serializationIssueHandler;

    protected InMemoryConfigSettingsImpl(
            ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers ,
            IssueHandler validationIssueHandler , IssueHandler serializationIssueHandler
    ) {
        super( serializers );
        this.validationIssueHandler = validationIssueHandler;
        this.serializationIssueHandler = serializationIssueHandler;
    }

    @Override
    public IssueHandler validationIssueHandler() {
        return this.validationIssueHandler;
    }

    @Override
    public IssueHandler serializationIssueHandler() {
        return this.serializationIssueHandler;
    }
}