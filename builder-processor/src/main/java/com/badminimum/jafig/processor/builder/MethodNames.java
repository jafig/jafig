package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.annotation.builder.BuilderStyle;

/**
 Pure naming functions. No compiler API involved, so they are trivial to unit test.
 */
final class MethodNames {
    private MethodNames() {
    }

    static String forStyle( BuilderStyle style , String property ) {
        return switch ( style ) {
            case FLUENT -> property;
            case JAVA_BEAN -> "set" + capitalize( property );
            case WITH_PREFIX -> "with" + capitalize( property );
            case USING_PREFIX -> "using" + capitalize( property );
        };
    }

    static String capitalize( String value ) {
        if ( value.isEmpty() ) {
            return value;
        }
        return Character.toUpperCase( value.charAt( 0 ) ) + value.substring( 1 );
    }
}
