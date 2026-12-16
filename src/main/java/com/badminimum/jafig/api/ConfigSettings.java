package com.badminimum.jafig.api;

import com.badminimum.jafig.api.result.issue.IssueHandler;
import com.badminimum.jafig.api.schema.ConfigSchemaSettings;

public interface ConfigSettings
        extends ConfigSchemaSettings {
    IssueHandler validationIssueHandler();

    IssueHandler serializationIssueHandler();

    interface InMemory
            extends ConfigSettings {}

    interface Persistent
            extends ConfigSettings {
        ConfigWriter writer();

        ConfigReader reader();
    }
}