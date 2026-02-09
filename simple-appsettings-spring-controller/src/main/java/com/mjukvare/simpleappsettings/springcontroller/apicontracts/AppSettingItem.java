package com.mjukvare.simpleappsettings.springcontroller.apicontracts;

import com.mjukvare.simpleappsettings.core.AppSetting;

/**
 * API response item representing a single app setting.
 *
 * @param name          the setting name (from @SettingType annotation or class name)
 * @param description   the setting description (from getDescription() method)
 * @param configuration the setting's configuration fields
 */
public record AppSettingItem(String name, String description, Object configuration) {

    /**
     * Create an AppSettingItem from an AppSetting.
     *
     * @param setting the app setting
     * @return the API response item
     */
    public static AppSettingItem from(AppSetting setting) {
        return new AppSettingItem(
                setting.getName(),
                setting.getDescription(),
                setting
        );
    }
}