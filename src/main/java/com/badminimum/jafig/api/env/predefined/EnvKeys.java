package com.badminimum.jafig.api.env.predefined;

import com.badminimum.jafig.api.env.EnvBinding;
import com.badminimum.jafig.impl.env.EnvBindingImpl;
import com.badminimum.jafig.impl.env.predefined.LangResultImpl;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Locale;
import java.util.stream.Stream;

@NullMarked
public interface EnvKeys {
    EnvBinding<String> DEBUGGER_ID = new EnvBindingImpl<>( "DEBUGGER_ID" , ( String t ) -> t );

    EnvBinding<Boolean> DEBUGGING_ENABLED = new EnvBindingImpl<>( "DEBUGGER_ENABLED" , Boolean::parseBoolean );

    EnvBinding<@Nullable Integer> DISPLAY = new EnvBindingImpl<>(
            "DISPLAY" , ( String input ) -> {
        try {
            return Integer.parseInt( input.substring( 1 ) );
        } catch ( NumberFormatException e ) {
            return null;
        }
    }
    );

    EnvBinding<@Nullable Path> EDITOR = EnvBinding.path( "EDITOR" );

    EnvBinding<@Nullable Path> HOME = EnvBinding.path( "HOME" );

    EnvBinding<@Nullable LangResult> LANG = new EnvBindingImpl<>(
            "LANG" , ( String input ) -> {
        String[] split = input.split( "\\." , 2 );
        return ( split.length != 2 )
               ? null
               : new LangResultImpl( Locale.of( split[0] ) , split[1] );
    }
    );

    EnvBinding<@Nullable Collection<Path>> PATHS = new EnvBindingImpl<>(
            "PATH" , ( String input ) -> {
        var split = input.split( ";" );
        try {
            return Stream.of( split ).map( ( String stringPath ) -> {
                try {
                    return Path.of( stringPath ).toRealPath();
                } catch ( IllegalArgumentException | IOException e ) {
                    throw new RuntimeException( e );
                }
            } ).toList();
        } catch ( RuntimeException e ) {
            return null;
        }
    }
    );

    EnvBinding<@Nullable Path> SHELL = EnvBinding.path( "SHELL" );

    EnvBinding<String> USER = new EnvBindingImpl<>( "USER" , ( String t ) -> t );
}

