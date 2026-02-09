package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;

import java.util.List;
import java.util.Optional;

/**
 * Provides the interface for managing app settings.
 */
public interface AppSettingManager {

    /**
     * Set the events to use for app setting events.
     *
     * @param events the events to use
     */
    void setEvents(AppSettingEvents events);

    /**
     * Save the given app setting to the store.
     * If a setting with the same name already exists, an exception is thrown.
     *
     * @param setting the app setting to save
     * @param <T>     the type of app setting
     */
    <T extends AppSetting> void save(T setting);

    /**
     * Update an existing app setting in the store.
     * The setting is identified by its name (from {@link SettingType} annotation or class name).
     *
     * @param setting the app setting with updated values
     * @param <T>     the type of app setting
     * @throws MissingAppSettingException if the app setting does not exist
     */
    <T extends AppSetting> void update(T setting);

    /**
     * Delete the app setting of the given type from the store.
     *
     * @param settingType the type of app setting to delete
     */
    void delete(Class<? extends AppSetting> settingType);

    /**
     * Get the app setting of the given type.
     *
     * @param settingType the type of app setting to get
     * @param <T>         the type of app setting
     * @return the app setting of the given type
     * @throws MissingAppSettingException if the app setting cannot be found in the store
     */
    <T extends AppSetting> T get(Class<T> settingType);

    /**
     * Find the app setting of the given type, returning empty if not found.
     *
     * @param settingType the type of app setting to find
     * @param <T>         the type of app setting
     * @return an Optional containing the app setting, or empty if not found
     */
    <T extends AppSetting> Optional<T> find(Class<T> settingType);

    /**
     * Get the app setting with the given name.
     *
     * @param settingName the name of the app setting to get
     * @return the app setting with the given name
     * @throws MissingAppSettingException if the app setting cannot be found in the store
     */
    AppSetting get(String settingName);

    /**
     * Find all app settings.
     *
     * @return a list of all app settings available
     */
    List<AppSetting> list();

    /**
     * Get the name identifier for a given app setting type.
     * Uses the {@link SettingType} annotation value if present,
     * otherwise falls back to the simple class name.
     *
     * @param settingType the app setting class
     * @return the name identifier
     */
    default String getSettingName(Class<? extends AppSetting> settingType) {
        SettingType annotation = settingType.getAnnotation(SettingType.class);
        return annotation != null ? annotation.value() : settingType.getSimpleName();
    }
}