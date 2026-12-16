package com.badminimum.jafig.api.builder;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.exception.NotImplementedException;
import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.result.issue.IssueHandler;
import com.badminimum.jafig.api.serialization.JafigSerializer;
import com.badminimum.jafig.api.storage.ConfigReader;
import com.badminimum.jafig.api.storage.ConfigStore;
import com.badminimum.jafig.api.storage.ConfigWriter;
import java.util.Collection;

public interface ConfigBuilder<C extends Config<C>, B extends ConfigBuilder<C, B>> {
    static InMemory inMemory() {
        throw new NotImplementedException();
    }

    static Persistent persistent( ConfigStore store ) {
        throw new NotImplementedException();
    }

    static Persistent persistent( ConfigWriter writer , ConfigReader reader ) {
        throw new NotImplementedException();
    }

    B validationIssueHandler( IssueHandler handler );

    B serializationIssueHandler( IssueHandler handler );

    B serializers( Collection<JafigSerializer<?>> serializers );

    B serializers( JafigSerializer<?>... serializers );

    B serializer( JafigSerializer<?> serializer );

    Result<C> build();

    interface InMemory
            extends ConfigBuilder<Config.InMemory, InMemory> {}

    interface Persistent
            extends ConfigBuilder<Config.Persistent, Persistent> {}
}