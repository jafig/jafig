package com.badminimum.jafig.impl;

import com.badminimum.jafig.api.ConfigSettings;
import com.badminimum.jafig.api.result.issue.IssueHandler;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.badminimum.jafig.api.storage.ConfigReader;
import com.badminimum.jafig.api.storage.ConfigWriter;
import com.google.common.collect.ImmutableMap;
import com.google.common.reflect.TypeToken;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PersistentConfigSettingsImpl
        extends AbstractConfigSettings
        implements ConfigSettings.Persistent {
    private final ConfigWriter writer;
    private final ConfigReader reader;
    private final IssueHandler validationIssueHandler;
    private final IssueHandler serializationIssueHandler;

    protected PersistentConfigSettingsImpl(
            ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers , ConfigWriter writer , ConfigReader reader ,
            IssueHandler validationIssueHandler , IssueHandler serializationIssueHandler
    ) {
        super( serializers );
        this.writer = writer;
        this.reader = reader;
        this.validationIssueHandler = validationIssueHandler;
        this.serializationIssueHandler = serializationIssueHandler;
    }

    public ConfigWriter writer() {
        return this.writer;
    }

    public ConfigReader reader() {
        return this.reader;
    }

    public IssueHandler validationIssueHandler() {
        return this.validationIssueHandler;
    }

    public IssueHandler serializationIssueHandler() {
        return this.serializationIssueHandler;
    }

    public ImmutableMap<TypeToken<?>, JafigSerializer<?>> serializers() {
        return this.serializers;
    }
}