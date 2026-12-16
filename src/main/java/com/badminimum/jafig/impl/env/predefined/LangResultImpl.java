package com.badminimum.jafig.impl.env.predefined;

import com.badminimum.jafig.api.env.predefined.LangResult;
import java.util.Locale;

public record LangResultImpl(
        Locale language ,

        String encoding
)
        implements LangResult {

}