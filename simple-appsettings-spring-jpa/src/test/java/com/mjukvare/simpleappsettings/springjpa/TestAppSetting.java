package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.SettingType;

/**
 * Test app setting for integration tests.
 */
@SettingType("test-setting")
public record TestAppSetting(String name, int value) implements AppSetting {
    @Override
    public String getDescription() {
        return "Test app setting for integration tests";
    }
}