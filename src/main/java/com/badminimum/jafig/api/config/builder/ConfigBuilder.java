package com.badminimum.jafig.api.config.builder;

import com.badminimum.jafig.api.config.Config;
import com.badminimum.jafig.api.config.exception.NotImplementedException;
import com.badminimum.jafig.api.config.failure.FailureHandler;
import com.badminimum.jafig.api.config.storage.ConfigSink;
import com.badminimum.jafig.api.config.storage.ConfigSource;
import com.badminimum.jafig.api.config.storage.ConfigStore;

public interface ConfigBuilder<C extends Config, B extends ConfigBuilder<C, B>> {
    static InMemory inMemory() {
        throw new NotImplementedException();
    }

    static Persistent persistent(ConfigStore store) {
        throw new NotImplementedException();
    }

    static Persistent persistent(ConfigSink sink, ConfigSource source) {
        throw new NotImplementedException();
    }

    B validationFailureHandler(FailureHandler handler);

    B serializationFailureHandler(FailureHandler handler);

    C build();

    interface InMemory extends ConfigBuilder<Config, InMemory> {
    }

    interface Persistent extends ConfigBuilder<Config.Persistent, Persistent> {
    }
}

