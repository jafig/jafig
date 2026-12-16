package com.badminimum.jafig.api.storage;

import com.badminimum.jafig.api.Config;
import com.badminimum.jafig.api.result.Result;

public interface ConfigWriter {
    Result<Void> write( Config config );
}
