package com.gaudaga.its.projectservice.exception.custom;

/**
 * Handles ProjectAlreadyExistsException responsibilities.
 */
public class ProjectAlreadyExistsException extends RuntimeException {

    public ProjectAlreadyExistsException(String message) {
        super(message);
    }
}
