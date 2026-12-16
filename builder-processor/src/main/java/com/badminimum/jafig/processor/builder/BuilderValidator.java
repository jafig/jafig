package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.annotation.builder.BuilderType;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.NestingKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 Phase 3: checks the contract and reports every problem it finds on the element it concerns.
 */
final class BuilderValidator {
    /**
     Unordered required properties produce 2^n stage interfaces, so n is capped.
     */
    static final int MAX_UNORDERED_REQUIRED = 8;

    private final Reporter reporter;
    private final Types types;
    private final Elements elements;

    BuilderValidator( Reporter reporter , Types types , Elements elements ) {
        this.reporter = reporter;
        this.types = types;
        this.elements = elements;
    }

    boolean validate( BuilderSpec spec ) {
        final TypeElement target = spec.target();
        final List<PropertySpec> properties = spec.propertySpecs();

        // Structural limits that make everything else meaningless: stop early.
        if ( target.getModifiers().contains( Modifier.PRIVATE ) ) {
            this.reporter.error( target , "Private types cannot get a generated builder" );
            return false;
        }
        if ( ( target.getKind() == ElementKind.CLASS ) && target.getModifiers().contains( Modifier.ABSTRACT ) ) {
            this.reporter.error( target , "Abstract classes cannot be built. Use an interface instead." );
            return false;
        }

        boolean ok = true;
        ok &= this.validateTypeRules( spec , properties );
        ok &= this.validateSteps( properties );
        ok &= this.validateMethodNames( properties );
        ok &= this.validateInterfaceShape( spec , properties );
        ok &= this.validateUnorderedCount( spec , properties );
        ok &= this.validateBuilderName( spec );
        if ( ok ) {
            // needs a valid spec, because it runs the planner
            ok = this.validateNameCollisions( spec );
        }
        return ok;
    }

    private boolean validateTypeRules( BuilderSpec spec , List<PropertySpec> properties ) {
        boolean ok = true;
        final boolean anyRequired = properties.stream().anyMatch( p -> !( p instanceof PropertySpec.Optional ) );

        if ( spec.builderType() == BuilderType.SIMPLE ) {
            for ( PropertySpec property : properties ) {
                if ( !( property instanceof PropertySpec.Optional ) ) {
                    this.reporter.error(
                            property.source() , "@RequiredForBuild is not allowed with BuilderType.SIMPLE" );
                    ok = false;
                }
            }
        } else if ( !anyRequired ) {
            this.reporter.error( spec.target() , "BuilderType.REQUIRED_FIELDS needs at least one @RequiredForBuild" );
            ok = false;
        }
        return ok;
    }

    private boolean validateSteps( List<PropertySpec> properties ) {
        boolean ok = true;
        final List<PropertySpec.RequiredInOrder> ordered = properties.stream()
                                                                     .filter(
                                                                             PropertySpec.RequiredInOrder.class::isInstance )
                                                                     .map( PropertySpec.RequiredInOrder.class::cast )
                                                                     .toList();

        for ( PropertySpec.RequiredInOrder property : ordered ) {
            if ( property.step() < 0 ) {
                this.reporter.error( property.source() , "step must be >= 0 (or omitted for unordered)" );
                ok = false;
            }
        }

        final Map<Integer, List<PropertySpec.RequiredInOrder>> byStep = ordered.stream()
                                                                               .collect( Collectors.groupingBy(
                                                                                       PropertySpec.RequiredInOrder::step ) );
        for ( var entry : byStep.entrySet() ) {
            if ( entry.getValue().size() > 1 ) {
                for ( PropertySpec property : entry.getValue() ) {
                    this.reporter.error( property.source() , "Step " + entry.getKey() + " is used more than once" );
                }
                ok = false;
            }
        }
        return ok;
    }

    private boolean validateMethodNames( List<PropertySpec> properties ) {
        boolean ok = true;
        final Set<String> seen = new HashSet<>();
        for ( PropertySpec property : properties ) {
            final String name = property.methodName();
            if ( !SourceVersion.isIdentifier( name ) || SourceVersion.isKeyword( name ) ) {
                this.reporter.error( property.source() , '\'' + name + "' is not a valid method name" );
                ok = false;
            } else if ( name.equals( "build" ) ) {
                this.reporter.error( property.source() , "'build' is reserved for the generated build() method" );
                ok = false;
            } else if ( !seen.add( name ) ) {
                this.reporter.error( property.source() , "Builder method '" + name + "' is defined more than once" );
                ok = false;
            }
        }
        return ok;
    }

    private boolean validateInterfaceShape( BuilderSpec spec , List<PropertySpec> properties ) {
        if ( spec.target().getKind() != ElementKind.INTERFACE ) {
            return true;
        }
        boolean ok = true;
        for ( PropertySpec property : properties ) {
            if ( !( property.source() instanceof ExecutableElement method ) ) {
                continue;
            }
            if ( !method.getParameters().isEmpty() || ( method.getReturnType().getKind() == TypeKind.VOID ) ) {
                this.reporter.error(
                        property.source() ,
                        "Annotated interface methods must have no parameters and a non-void return type"
                );
                ok = false;
            } else if ( !method.getTypeParameters().isEmpty() ) {
                // <X> X value() has no counterpart on the builder: its type variable would have to be fixed
                this.reporter.error( property.source() , "Generic methods are not supported as builder properties" );
                ok = false;
            }
        }
        return ok;
    }

    private boolean validateBuilderName( BuilderSpec spec ) {
        final String name = spec.builderName();
        if ( !SourceVersion.isIdentifier( name ) || SourceVersion.isKeyword( name ) ) {
            this.reporter.error( spec.target() , '\'' + name + "' is not a valid builder name" );
            return false;
        }
        // the builder is generated into the same package, so it would overwrite the type it builds
        if ( ( spec.target().getNestingKind() == NestingKind.TOP_LEVEL ) &&
             name.contentEquals( spec.target().getSimpleName() ) ) {
            this.reporter.error( spec.target() , "The builder name must differ from the name of the built type" );
            return false;
        }
        return true;
    }

    /**
     A nested interface cannot share its simple name with the enclosing one.
     */
    private boolean validateNameCollisions( BuilderSpec spec ) {
        final StagePlan plan = new StagePlanner().plan( spec.propertySpecs() );
        final Set<String> nested = plan.stages()
                                       .stream()
                                       .map( StagePlan.Stage::name )
                                       .filter( stageName -> !stageName.equals(
                                               plan.entry() ) ) // the entry stage is the builder itself
                                       .collect( Collectors.toCollection( HashSet::new ) );
        nested.add( "Handler" );
        if ( nested.contains( spec.builderName() ) ) {
            this.reporter.error(
                    spec.target() ,
                    '\'' + spec.builderName() + "' clashes with a nested interface of the generated builder"
            );
            return false;
        }
        return true;
    }

    private boolean validateUnorderedCount( BuilderSpec spec , List<PropertySpec> properties ) {
        final long unordered = properties.stream().filter( PropertySpec.Required.class::isInstance ).count();
        final long hiddenOptional = properties.stream()
                                              .filter( PropertySpec.Optional.class::isInstance )
                                              .filter( PropertySpec::hideAfterSet )
                                              .count();
        final long stateful = unordered + hiddenOptional;
        if ( stateful > MAX_UNORDERED_REQUIRED ) {
            this.reporter.error(
                    spec.target() , "At most " + MAX_UNORDERED_REQUIRED +
                                    " unordered required/hidden optional properties are supported (found " + stateful +
                                    "). Give required properties a step or keep optional setters visible"
            );
            return false;
        }
        return true;
    }
}