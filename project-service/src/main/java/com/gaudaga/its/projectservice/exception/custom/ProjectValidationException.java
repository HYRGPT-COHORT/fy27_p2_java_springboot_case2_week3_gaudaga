package com.gaudaga.its.projectservice.exception.custom;

/**
 * Handles ProjectValidationException responsibilities.
 */
public class ProjectValidationException extends RuntimeException {

    public ProjectValidationException(String message) {
        super(message);
    }
}
