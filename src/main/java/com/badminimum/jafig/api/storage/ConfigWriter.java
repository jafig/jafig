package com.badminimum.jafig.api.storage;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.result.Empty;
import com.badminimum.jafig.api.result.Result;

public interface ConfigWriter {
    Result<Empty> write(Config config);
}
