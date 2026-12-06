package com.badminimum.jafig.api;

import com.badminimum.jafig.api.failure.FailureHandler;
import com.badminimum.jafig.api.schema.ConfigSchemaSettings;
import com.badminimum.jafig.api.storage.ConfigReader;
import com.badminimum.jafig.api.storage.ConfigWriter;

public interface ConfigSettings extends ConfigSchemaSettings {
    FailureHandler validationFailureHandler();

    FailureHandler serializationFailureHandler();

    interface Persistent extends ConfigSettings {
        ConfigWriter writer();

        ConfigReader reader();
    }
}
