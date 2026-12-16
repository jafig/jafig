package com.badminimum.jafig.api;

import com.badminimum.jafig.api.result.issue.IssueHandler;
import com.badminimum.jafig.api.schema.ConfigSchemaSettings;
import com.badminimum.jafig.api.storage.ConfigReader;
import com.badminimum.jafig.api.storage.ConfigWriter;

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