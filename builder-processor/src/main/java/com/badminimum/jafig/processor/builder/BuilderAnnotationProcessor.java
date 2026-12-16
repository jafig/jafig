package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.annotation.builder.GenerateBuilder;
import com.google.auto.service.AutoService;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import java.util.HashSet;
import java.util.Set;

/**
 Orchestration only: discover -> parse -> validate -> plan -> generate -> write.
 All real work lives in the collaborators.
 */
@AutoService(Processor.class)
public class BuilderAnnotationProcessor
        extends AbstractProcessor {
    private Reporter reporter;
    private BuilderSpecParser parser;
    private BuilderValidator validator;
    private StagePlanner planner;
    private BuilderGenerator generator;
    private BuilderWriter writer;

    private static boolean isSupportedKind( ElementKind kind ) {
        return ( kind == ElementKind.CLASS ) || ( kind == ElementKind.RECORD ) || ( kind == ElementKind.INTERFACE );
    }

    @Override
    public Set<String> getSupportedAnnotationTypes() {
        return Set.of( GenerateBuilder.class.getCanonicalName() );
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public synchronized void init( ProcessingEnvironment env ) {
        super.init( env );
        this.reporter = new Reporter( env.getMessager() );
        this.parser = new BuilderSpecParser( this.reporter , env.getTypeUtils() );
        this.validator = new BuilderValidator( this.reporter , env.getTypeUtils() , env.getElementUtils() );
        this.planner = new StagePlanner();
        this.generator = new BuilderGenerator( env.getElementUtils() );
        this.writer = new BuilderWriter( env.getFiler() , this.reporter );
    }

    @Override
    public boolean process( Set<? extends TypeElement> annotations , RoundEnvironment roundEnv ) {
        // Two types must not generate the same file (a custom name() can easily collide)
        final Set<String> generated = new HashSet<>();
        for ( Element element : roundEnv.getElementsAnnotatedWith( GenerateBuilder.class ) ) {
            if ( !( element instanceof TypeElement type ) || !isSupportedKind( type.getKind() ) ) {
                this.reporter.error(
                        element , "@GenerateBuilder is only supported on classes, records and interfaces" );
                continue;
            }

            final BuilderSpec spec = this.parser.parse( type );
            if ( ( spec == null ) || !this.validator.validate( spec ) ) {
                continue;
            }

            final String packageName = this.processingEnv.getElementUtils()
                                                         .getPackageOf( type )
                                                         .getQualifiedName()
                                                         .toString();
            if ( !generated.add( packageName + '.' + spec.builderName() ) ) {
                this.reporter.error(
                        type , "Another @GenerateBuilder in this compilation already generates '" + spec.builderName() +
                               "' in package '" + packageName + "'. Use name() to pick a different one"
                );
                continue;
            }

            final StagePlan plan = this.planner.plan( spec.propertySpecs() );
            this.writer.write( this.generator.generate( spec , plan ) , type );
        }
        return false;
    }
}