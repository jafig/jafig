package com.badminimum.jafig.processor.builder;

import com.badminimum.jafig.processor.builder.StagePlan.Stage;
import com.badminimum.jafig.processor.builder.StagePlan.Transition;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 Pure planning logic, no compiler API. Decides which interfaces exist and where each method leads.
 */
final class StagePlanner {
    static final String READY = "Ready";

    static String stepName( PropertySpec property ) {
        return MethodNames.capitalize( property.name() ) + "Step";
    }

    private static String stateName( List<PropertySpec> tracked , int mask ) {
        if ( mask == 0 ) {
            return READY;
        }
        final StringBuilder name = new StringBuilder( "Requires" );
        boolean first = true;
        for ( int i = 0 ; i < tracked.size() ; i++ ) {
            if ( ( mask & ( 1 << i ) ) != 0 ) {
                if ( !first ) {
                    name.append( "And" );
                }
                name.append( MethodNames.capitalize( tracked.get( i ).name() ) );
                first = false;
            }
        }
        return name.toString();
    }

    StagePlan plan( List<PropertySpec> properties ) {
        final List<PropertySpec.RequiredInOrder> ordered = properties.stream()
                                                                     .filter(
                                                                             PropertySpec.RequiredInOrder.class::isInstance )
                                                                     .map( PropertySpec.RequiredInOrder.class::cast )
                                                                     .sorted( Comparator.comparingInt(
                                                                             PropertySpec.RequiredInOrder::step ) )
                                                                     .toList();
        final List<PropertySpec> required = properties.stream()
                                                      .filter( PropertySpec.Required.class::isInstance )
                                                      .toList();
        final List<PropertySpec> hiddenOptional = properties.stream()
                                                            .filter( PropertySpec.Optional.class::isInstance )
                                                            .filter( PropertySpec::hideAfterSet )
                                                            .toList();
        final List<PropertySpec> tracked = new ArrayList<>( required );
        tracked.addAll( hiddenOptional );

        if ( tracked.size() > 30 ) {
            throw new IllegalArgumentException( "Too many stateful properties: " + tracked.size() );
        }
        final int full = ( 1 << tracked.size() ) - 1;
        final int requiredMask = ( 1 << required.size() ) - 1;
        final String firstState = stateName( tracked , full );
        final List<Stage> stages = new ArrayList<>();

        for ( int i = 0 ; i < ordered.size() ; i++ ) {
            final PropertySpec.RequiredInOrder current = ordered.get( i );
            final String next = ( ( i + 1 ) < ordered.size() )
                                ? stepName( ordered.get( i + 1 ) )
                                : firstState;
            stages.add( new Stage( stepName( current ) , List.of( new Transition( current , next ) ) , false ) );
        }

        for ( int mask = full ; mask >= 0 ; mask-- ) {
            final List<Transition> transitions = new ArrayList<>();
            for ( int i = 0 ; i < tracked.size() ; i++ ) {
                if ( ( mask & ( 1 << i ) ) != 0 ) {
                    transitions.add( new Transition( tracked.get( i ) , stateName( tracked , mask & ~( 1 << i ) ) ) );
                }
            }
            final String self = stateName( tracked , mask );
            for ( PropertySpec property : properties ) {
                if ( ( property instanceof PropertySpec.Optional ) && !property.hideAfterSet() ) {
                    transitions.add( new Transition( property , self ) );
                }
            }
            final boolean allRequiredSet = ( mask & requiredMask ) == 0;
            stages.add( new Stage( self , List.copyOf( transitions ) , allRequiredSet ) );
        }

        final String entry = ordered.isEmpty()
                             ? firstState
                             : stepName( ordered.get( 0 ) );
        return new StagePlan( entry , List.copyOf( stages ) );
    }
}
