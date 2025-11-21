package com.mjukvare.simpleappsettings.core.exceptions;

import com.mjukvare.simpleappsettings.core.AppSetting;

public class AlreadyExistsException extends RuntimeException {
    public AlreadyExistsException(AppSetting appSetting) {
        super("An app setting with name %s already exists in the store.".formatted(appSetting.getName()));
    }
}
