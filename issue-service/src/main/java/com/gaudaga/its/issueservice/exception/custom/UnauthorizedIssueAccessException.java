package com.gaudaga.its.issueservice.exception.custom;

/**
 * Handles UnauthorizedIssueAccessException responsibilities.
 */
public class UnauthorizedIssueAccessException extends RuntimeException {

    public UnauthorizedIssueAccessException(String message) {
        super(message);
    }
}
