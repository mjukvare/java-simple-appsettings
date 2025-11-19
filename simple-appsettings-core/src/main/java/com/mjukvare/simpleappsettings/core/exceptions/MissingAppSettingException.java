package com.mjukvare.simpleappsettings.core.exceptions;

import com.mjukvare.simpleappsettings.core.Parameters;

public class MissingAppSettingException extends RuntimeException {
    public MissingAppSettingException(String appsettingName) {
        super("There's no app setting in the store for type %s. Did you forget to save the app setting?"
                .formatted(appsettingName)
        );
    }

    public MissingAppSettingException(Class<? extends Parameters> type) {
        this(type.getSimpleName());
    }
}
