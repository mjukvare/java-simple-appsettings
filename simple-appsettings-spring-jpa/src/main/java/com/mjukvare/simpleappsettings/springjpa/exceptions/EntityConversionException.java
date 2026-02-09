package com.mjukvare.simpleappsettings.springjpa.exceptions;

public class EntityConversionException extends RuntimeException {
    public EntityConversionException(String settingName, Throwable cause) {
        super("Failed to convert entity to AppSetting: %s".formatted(settingName), cause);
    }
}