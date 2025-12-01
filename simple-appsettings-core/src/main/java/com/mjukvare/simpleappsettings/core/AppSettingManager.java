
package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;
import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * A simple class for managing app settings with backing setting store, see {@link SettingsStore}.
 */
public class AppSettingManager {
    private static final Logger log = LoggerFactory.getLogger(AppSettingManager.class);
    private AppSettingEvents events = new AppSettingEvents();

    /**
     * Create a new AppSettingManager with the given store.
     * @param store the store to use for persistence.
     */
    public AppSettingManager(SettingsStore store) {
        this.store = store;
        log.debug("AppSettingsManager initialized with store: {}", store.getClass().getSimpleName());
    }

    private final SettingsStore store;

    /**
     * Set the events to use for app setting events.
     * @param events the events to use.
     */
    public void setEvents(AppSettingEvents events) {
        this.events = events != null ? events : new AppSettingEvents();
    }

    /**
     * Save the given app setting to the store.
     * <p>
     * The app setting's name is automatically set to the class name of the given app setting type.
     * If the name contains 'AppSetting' it is removed from the name.
     * </p>
     *
     * @param appSetting the new app setting.
     * @throws AlreadyExistsException if the app setting already exists in the store.
     */
    public void save(AppSetting appSetting) {
        log.debug("Attempting to save app setting: {}", appSetting.getName());

        String appsettingName = getAppSettingName(appSetting.getClass());
        if (store.find(appsettingName).isPresent()) {
            log.warn("App setting '{}' already exists in store", appSetting.getName());
            throw new AlreadyExistsException(appSetting);
        }

        appSetting.setName(appsettingName);

        store.save(appSetting);
        log.info("Saved app setting: {} (enabled: {})", appSetting.getName(), appSetting.isEnabled());

        events.invokeCreated(new OnCreatedContext(appSetting));
    }

    /**
     * Delete the app setting of the given type from the store.
     *
     * @param appsettingType the type of app setting to delete.
     */
    public void delete(Class<? extends AppSetting> appsettingType) {
        AppSetting appSetting = get(appsettingType);
        store.delete(appSetting);
        log.info("Deleted app setting: {}", appSetting.getName());
        events.invokeDeleted(new OnDeletedContext(appSetting));
    }

    /**
     * Enables the app setting of the given type.
     *
     * @param appsettingType the type of app setting to enable.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public void enable(Class<? extends AppSetting> appsettingType) {
        log.debug("Enabling app setting: {}", appsettingType.getSimpleName());
        AppSetting appSetting = get(appsettingType);

        appSetting.enable();
        store.save(appSetting);
        log.info("Enabled app setting: {}", appSetting.getName());
        events.invokeEnabled(new OnEnabledContext(appSetting));
    }

    /**
     * Disables the app setting of the given type.
     *
     * @param type the type of app setting to disable.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public void disable(Class<? extends AppSetting> type) {
        log.debug("Disabling app setting: {}", type.getSimpleName());
        AppSetting appSetting = get(type);

        appSetting.disable();
        store.save(appSetting);
        log.info("Disabled app setting: {}", appSetting.getName());
        events.invokeDisabled(new OnDisabledContext(appSetting));
    }

    /**
     * Get the app setting of the given type.
     *
     * @param appsettingType the type of app setting to get.
     * @return the app setting of the given appsettingType.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public AppSetting get(Class<? extends AppSetting> appsettingType) {
        log.debug("Getting app setting by appsettingType: {}", appsettingType.getSimpleName());
        return get(getAppSettingName(appsettingType));
    }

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
    public AppSetting get(String appsettingName) {
        log.debug("Getting app setting by name: {}", appsettingName);
        Optional<AppSetting> optional = store.find(appsettingName);
        if (optional.isEmpty()) {
            log.warn("App setting not found: {}", appsettingName);
            throw new MissingAppSettingException(appsettingName);
        }

        log.trace("Found app setting: {}", appsettingName);
        return optional.get();
    }

    /**
     * Find all app settings.
     *
     * @return a list of all app settings available, enabled or disabled.
     */
    public List<AppSetting> list() {
        return store.findAll();
    }

    /**
     * Check if the app setting of the given type is enabled.
     * @param appsettingType the type of app setting to check.
     * @return true if the app setting is enabled, false otherwise.
     */
    public boolean isEnabled(Class<? extends AppSetting> appsettingType) {
        AppSetting appSetting = get(appsettingType);
        return appSetting.isEnabled();
    }

    /**
     * Update the app setting's parameters.
     *
     * @param parameters the new parameters.
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public <T extends Parameters> void updateParameters(Class<? extends AppSetting> appsettingType, T parameters) {
        if (parameters == null) throw new IllegalArgumentException("parameters cannot be null");
        AppSetting appSetting = get(appsettingType);

        appSetting.setParameters(parameters);
        store.save(appSetting);
        events.invokeParametersUpdated(new OnParametersUpdatedContext(appSetting));
    }

    private String getAppSettingName(Class<?> appsettingType) {
        String suffix = "AppSetting";

        String name = appsettingType.getSimpleName();
        if (name.endsWith(suffix)) {
            name = name.substring(0, name.length() - suffix.length());
        }
        return name;
    }
}
