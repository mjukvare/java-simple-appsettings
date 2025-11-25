package com.mjukvare.simpleappsettings.core.exceptions;

import com.mjukvare.simpleappsettings.core.AppSetting;

public class NoParametersException extends RuntimeException {
    public NoParametersException(AppSetting appSetting) {
        super("No parameters defined for app setting %s".formatted(appSetting.getName()));
    }
}
