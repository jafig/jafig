package com.badminimum.jafig.processor.builder;

import java.util.List;

/**
 Compiler-independent description of the generated interfaces.

 @param entry  name of the stage returned by {@code Builder.builder()}
 @param stages every stage interface to generate
 */
record StagePlan(
        String entry ,

        List<Stage> stages
) {

    /**
     One generated interface.

     @param buildable true if this stage exposes {@code build()}
     */
    record Stage(
            String name ,

            List<Transition> methods ,

            boolean buildable
    ) {}

    /**
     A method on a stage and the name of the stage it returns.
     */
    record Transition(
            PropertySpec property ,

            String returns
    ) {}
}