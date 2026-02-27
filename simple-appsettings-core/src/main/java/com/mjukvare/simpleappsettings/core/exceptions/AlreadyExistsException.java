package com.mjukvare.simpleappsettings.core.exceptions;

/**
 * Exception thrown when attempting to save an app setting that already exists.
 */
public class AlreadyExistsException extends RuntimeException {
    /**
     * Create an AlreadyExistsException.
     * @param name the name of the app setting that already exists.
     */
    public AlreadyExistsException(String name) {
        super("An app setting with name '%s' already exists in the store.".formatted(name));
    }
}
