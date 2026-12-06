package com.badminimum.jafig.api.config;

import com.badminimum.jafig.api.config.failure.FailureHandler;
import com.badminimum.jafig.api.config.schema.ConfigSchemaSettings;
import com.badminimum.jafig.api.config.storage.ConfigReader;
import com.badminimum.jafig.api.config.storage.ConfigWriter;

public interface ConfigSettings extends ConfigSchemaSettings {
    FailureHandler validationFailureHandler();

    FailureHandler serializationFailureHandler();

    interface Persistent extends ConfigSettings {
        ConfigWriter writer();

        ConfigReader reader();
    }
}
