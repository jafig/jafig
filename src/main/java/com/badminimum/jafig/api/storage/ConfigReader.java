package com.badminimum.jafig.api.storage;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.schema.ConfigSchema;

public interface ConfigReader {
    Config read(ConfigSchema config);
}
