package com.gaudaga.its.issueservice.exception.custom;

/**
 * Handles IssueNotFoundException responsibilities.
 */
public class IssueNotFoundException extends RuntimeException {

    public IssueNotFoundException(String message) {
        super(message);
    }
}
