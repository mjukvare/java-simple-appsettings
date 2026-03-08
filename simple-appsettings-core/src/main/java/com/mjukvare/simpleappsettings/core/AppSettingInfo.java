package com.mjukvare.simpleappsettings.core;

/**
 * Lightweight representation of a persisted app setting.
 *
 * @param name          the unique identifier of the setting
 * @param type          the simple class name of the setting type (e.g. {@code "DarkModeSettings"})
 * @param isFeatureFlag whether this setting implements {@link FeatureFlag}
 */
public record AppSettingInfo(String name, String type, boolean isFeatureFlag) {
}