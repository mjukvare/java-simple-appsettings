package com.mjukvare.simpleappsettings.core.exceptions;

import com.mjukvare.simpleappsettings.core.AppSetting;

public class MissingAppSettingException extends RuntimeException {
    public MissingAppSettingException(String appsettingName) {
        super("There's no app setting in the store for type %s. Did you forget to save the app setting?"
                .formatted(appsettingName)
        );
    }

    public MissingAppSettingException(Class<AppSetting> type) {
        this(type.getSimpleName());
    }
}
