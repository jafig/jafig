package com.badminimum.jafig.test.processor.builder;

import com.palantir.javapoet.JavaFile;

import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;
import java.io.IOException;

/**
 * The only class that touches the {@link Filer}.
 */
public final class BuilderWriter {
    private final Filer filer;
    private final Reporter reporter;

    BuilderWriter(Filer filer, Reporter reporter) {
        this.filer = filer;
        this.reporter = reporter;
    }

    void write(JavaFile file, Element origin) {
        try {
            file.writeTo(this.filer);
        } catch (IOException e) {
            this.reporter.error(origin, "Could not write the generated builder: " + e.getMessage());
        }
    }
}
