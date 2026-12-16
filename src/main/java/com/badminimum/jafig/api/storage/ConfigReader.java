package com.badminimum.jafig.api.storage;

import com.badminimum.jafig.api.result.Result;
import com.badminimum.jafig.api.schema.ConfigSchema;

public interface ConfigReader {
    Result<ReadConfig> read( ConfigSchema config );
}
