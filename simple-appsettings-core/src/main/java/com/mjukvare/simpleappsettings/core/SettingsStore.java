package com.mjukvare.simpleappsettings.core;

import java.util.List;
import java.util.Optional;

/**
 * Store for app settings that provide basic functionality for storing, retrieving,
 * and deleting app settings.
 */
public interface SettingsStore {

    /**
     * Find all app settings.
     * @return a list of all app settings available, enabled or disabled.
     */
    List<AppSetting<Parameters>> findAll();

    /**
     * Find an app setting by name.
     * @param name the name of the app setting.
     * @return the app setting if found, otherwise empty.
     * @param <T> the type of the parameters.
     */
    <T extends Parameters> Optional<AppSetting<T>> find(String name);

    /**
     * Save an app setting.
     * @param appSetting the app setting to save.
     * @param <T> the type of the parameters.
     */
    <T extends Parameters> void save(AppSetting<T> appSetting);

    /**
     * Delete an app setting.
     * @param appSetting the app setting to delete.
     */
    void delete(AppSetting<?> appSetting);
}
