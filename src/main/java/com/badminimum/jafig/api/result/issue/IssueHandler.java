package com.badminimum.jafig.api.result.issue;

import org.jspecify.annotations.NullMarked;
import java.util.Optional;

@FunctionalInterface
@NullMarked
public interface IssueHandler {
    Optional<Issue> handle( Issue issue ) throws Exception;
}
