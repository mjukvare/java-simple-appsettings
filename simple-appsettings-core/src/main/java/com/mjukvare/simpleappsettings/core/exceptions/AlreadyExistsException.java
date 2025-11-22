package com.mjukvare.simpleappsettings.core.exceptions;

import com.mjukvare.simpleappsettings.core.AppSetting;

/**
 * Exception thrown when attempting to save an app setting that already exists.
 */
public class AlreadyExistsException extends RuntimeException {
    /**
     * Create an AlreadyExistsException.
     * @param appSetting the app setting that already exists.
     */
    public AlreadyExistsException(AppSetting appSetting) {
        super("An app setting with name %s already exists in the store.".formatted(appSetting.getName()));
    }
}
