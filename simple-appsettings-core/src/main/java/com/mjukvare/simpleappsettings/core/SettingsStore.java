package com.mjukvare.simpleappsettings.core;

import java.util.List;
import java.util.Optional;

/**
 * Store for app settings that provide basic functionality for storing, retrieving,
 * and deleting app settings.
 */
public interface SettingsStore {

    /**
     * List all app settings as lightweight info objects.
     * @return a list of all app setting names and descriptions.
     */
    List<AppSettingInfo> listAll();

    /**
     * Check if an app setting with the given name exists.
     * @param name the name of the app setting.
     * @return true if the app setting exists, false otherwise.
     */
    boolean exists(String name);

    /**
     * Find an app setting by name, deserializing into the given type.
     * @param name the name of the app setting.
     * @param type the class to deserialize into.
     * @param <T> the type of app setting.
     * @return the app setting if found, otherwise empty.
     */
    <T extends AppSetting> Optional<T> find(String name, Class<T> type);

    /**
     * Save an app setting.
     * @param appSetting the app setting to save.
     */
    void save(AppSetting appSetting);

    /**
     * Delete an app setting.
     * @param appSetting the app setting to delete.
     */
    void delete(AppSetting appSetting);
}