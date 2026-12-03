package com.badminimum.jafig.api.config;

import com.badminimum.jafig.api.config.failure.FailureHandler;
import com.badminimum.jafig.api.config.storage.ConfigSink;
import com.badminimum.jafig.api.config.storage.ConfigSource;

public interface ConfigSettings {
    FailureHandler validationFailureHandler();

    FailureHandler serializationFailureHandler();

    interface Persistent extends ConfigSettings {
        ConfigSource source();

        ConfigSink sink();
    }
}
