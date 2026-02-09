package com.mjukvare.simpleappsettings.core;

/**
 * Test app setting for unit tests.
 */
@SettingType("test")
public record TestAppSetting(String name, int value) implements AppSetting {
    @Override
    public String getDescription() {
        return "Test app setting for unit tests";
    }
}