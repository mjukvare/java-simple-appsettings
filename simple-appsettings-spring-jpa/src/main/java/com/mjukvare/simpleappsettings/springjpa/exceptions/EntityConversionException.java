package com.mjukvare.simpleappsettings.springjpa.exceptions;

import com.mjukvare.simpleappsettings.springjpa.AppSettingEntity;

public class EntityConversionException extends RuntimeException {
    public EntityConversionException(AppSettingEntity entity) {
        super("Failed to instantiate AppSetting from entity: %s".formatted(entity.getType()));
    }
}
