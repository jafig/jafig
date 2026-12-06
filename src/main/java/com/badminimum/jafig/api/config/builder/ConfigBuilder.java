package com.badminimum.jafig.api.config.builder;

import com.badminimum.jafig.api.config.Config;
import com.badminimum.jafig.api.config.exception.NotImplementedException;
import com.badminimum.jafig.api.config.failure.FailureHandler;
import com.badminimum.jafig.api.config.serialization.JafigSerializer;
import com.badminimum.jafig.api.config.storage.ConfigReader;
import com.badminimum.jafig.api.config.storage.ConfigStore;
import com.badminimum.jafig.api.config.storage.ConfigWriter;

import java.util.Collection;

public interface ConfigBuilder<C extends Config, B extends ConfigBuilder<C, B>> {
    static InMemory inMemory() {
        throw new NotImplementedException();
    }

    static Persistent persistent(ConfigStore store) {
        throw new NotImplementedException();
    }

    static Persistent persistent(ConfigWriter writer, ConfigReader reader) {
        throw new NotImplementedException();
    }

    B validationFailureHandler(FailureHandler handler);

    B serializationFailureHandler(FailureHandler handler);

    B serializers(Collection<JafigSerializer<?>> serializers);

    B serializers(JafigSerializer<?>... serializers);

    B serializer(JafigSerializer<?> serializer);

    C build();

    interface InMemory extends ConfigBuilder<Config, InMemory> {
    }

    interface Persistent extends ConfigBuilder<Config.Persistent, Persistent> {
    }
}

