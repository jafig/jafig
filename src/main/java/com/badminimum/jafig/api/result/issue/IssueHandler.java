package com.badminimum.jafig.api.failure;

import com.badminimum.jafig.api.result.Issue;
import org.jspecify.annotations.NullMarked;

import java.util.Optional;

@FunctionalInterface
@NullMarked
public interface IssueHandler {
    Optional<Issue> handle(Issue issue) throws Exception;
}
