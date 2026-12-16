package com.badminimum.jafig.annotation.builder;

/**
 Controls whether a builder setter remains available after it has been called.
 */
public enum AfterSet {
    /**
     Use the value configured on {@link GenerateBuilder}.
     */
    INHERIT,
    /**
     Keep the setter available after it has been called.
     */
    KEEP,
    /**
     Hide the setter from the returned builder stage after it has been called.
     */
    HIDE
}
