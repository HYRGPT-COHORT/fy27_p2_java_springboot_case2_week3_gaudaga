package com.gaudaga.its.projectservice.exception.custom;

/**
 * Handles ProjectNotFoundException responsibilities.
 */
public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(String message) {
        super(message);
    }
}
