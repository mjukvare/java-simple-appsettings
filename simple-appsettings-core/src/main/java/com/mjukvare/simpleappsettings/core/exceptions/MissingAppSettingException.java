package com.mjukvare.simpleappsettings.core.exceptions;

/**
 * Exception thrown when an app setting is requested that is not present in the store.
 */
public class MissingAppSettingException extends RuntimeException {
    /**
     * Create a MissingAppSettingException.
     * @param appsettingName the name of the app setting that is missing.
     */
    public MissingAppSettingException(String appsettingName) {
        super("There's no app setting in the store for type %s. Did you forget to save the app setting?"
                .formatted(appsettingName)
        );
    }
}
