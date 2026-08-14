package com.gaudaga.its.projectservice.exception.custom;

/**
 * Handles UnauthorizedProjectAccessException responsibilities.
 */
public class UnauthorizedProjectAccessException extends RuntimeException {

    public UnauthorizedProjectAccessException(String message) {
        super(message);
    }
}
