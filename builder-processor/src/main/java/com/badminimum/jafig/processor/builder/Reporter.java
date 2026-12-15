package com.badminimum.jafig.test.processor.builder;

import javax.annotation.processing.Messager;
import javax.lang.model.element.Element;
import javax.tools.Diagnostic;

/**
 * Thin wrapper around {@link Messager} so the other classes don't depend on the javax.tools API.
 */
public final class Reporter {
    private final Messager messager;

    Reporter(Messager messager) {
        this.messager = messager;
    }

    void error(Element where, CharSequence message) {
        this.messager.printMessage(Diagnostic.Kind.ERROR, message, where);
    }

    void warning(Element where, CharSequence message) {
        this.messager.printMessage(Diagnostic.Kind.WARNING, message, where);
    }
}

