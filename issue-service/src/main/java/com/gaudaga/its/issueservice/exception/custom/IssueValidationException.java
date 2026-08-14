package com.gaudaga.its.issueservice.exception.custom;

/**
 * Handles IssueValidationException responsibilities.
 */
public class IssueValidationException extends RuntimeException {

    public IssueValidationException(String message) {
        super(message);
    }
}
