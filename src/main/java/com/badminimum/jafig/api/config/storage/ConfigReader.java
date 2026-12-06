package com.badminimum.jafig.api.config.storage;

import com.badminimum.jafig.api.config.Config;
import com.badminimum.jafig.api.config.schema.ConfigSchema;

public interface ConfigReader {
    Config read(ConfigSchema config);
}
