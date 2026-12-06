package com.badminimum.jafig.api.config.storage;

import com.badminimum.jafig.api.config.Config;

public interface ConfigWriter {
    void write(Config config);
}
