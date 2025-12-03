package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.AppSettingEvents;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;

import java.util.List;

/**
 * Provides the interface for managing app settings.
 */
public interface AppSettingManager {
    /**
     * Set the events to use for app setting events.
     * @param events the events to use.
     */
    void setEvents(AppSettingEvents events);

    /**
     * Save the given app setting to the store.
     * @param appSetting the new app setting.
     */
    void save(AppSetting appSetting);

    /**
     * Delete the app setting of the given type from the store.
     *
     * @param appsettingType the type of app setting to delete.
     */
    void delete(Class<? extends AppSetting> appsettingType);

    /**
     * Enables the app setting of the given type.
     *
     * @param appsettingType the type of app setting to enable.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    void enable(Class<? extends AppSetting> appsettingType);

    /**
     * Disables the app setting of the given type.
     *
     * @param type the type of app setting to disable.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    void disable(Class<? extends AppSetting> type);

    /**
     * Get the app setting of the given type.
     *
     * @param appsettingType the type of app setting to get.
     * @return the app setting of the given appsettingType.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    AppSetting get(Class<? extends AppSetting> appsettingType);

    /**
     * Get the app setting with the given name.
     * <p>
     * Remember, the name of the app setting is automatically set to the class name of the given app setting type,
     * and if the name contains 'AppSetting' it is removed from the name. E.g., an app setting of the type
     * 'DeletionIntervalAppSetting' will have the name 'DeletionInterval'.
     * </p>
     *
     * @param appsettingName the name of the app setting to get.
     * @return the app setting with the given name.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    AppSetting get(String appsettingName);

    /**
     * Find all app settings.
     *
     * @return a list of all app settings available, enabled or disabled.
     */
    List<AppSetting> list();

    /**
     * Check if the app setting of the given type is enabled.
     * @param appsettingType the type of app setting to check.
     * @return true if the app setting is enabled, false otherwise.
     */
    boolean isEnabled(Class<? extends AppSetting> appsettingType);

    /**
     * Update the app setting's parameters.
     *
     * @param parameters the new parameters.
     */
    <T extends Parameters> void updateParameters(Class<? extends AppSetting> appsettingType, T parameters);

    default String getAppSettingName(Class<?> appsettingType) {
        String suffix = "AppSetting";

        String name = appsettingType.getSimpleName();
        if (name.endsWith(suffix)) {
            name = name.substring(0, name.length() - suffix.length());
        }
        return name;
    }
}
