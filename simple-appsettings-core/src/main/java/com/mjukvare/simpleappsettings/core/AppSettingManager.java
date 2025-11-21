
package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * A class for managing app settings with backing setting store, see {@link SettingsStore}.
 */
public class AppSettingManager {
    private static final Logger log = LoggerFactory.getLogger(AppSettingManager.class);

    public AppSettingManager(SettingsStore store) {
        this.store = store;
        log.debug("AppSettingsManager initialized with store: {}", store.getClass().getSimpleName());
    }

    private final SettingsStore store;

    public void save(AppSetting appSetting) {
        if (appSetting.getParameters() == null) throw new IllegalArgumentException("parameters cannot be null");

        log.debug("Attempting to save app setting: {}", appSetting.getName());

        if (store.find(appSetting.getName()).isPresent()) {
            log.warn("App setting '{}' already exists in store", appSetting.getName());
            throw new AlreadyExistsException(appSetting);
        }

        String appsettingName = getAppSettingName(appSetting.getClass());
        appSetting.setName(appsettingName);

        store.save(appSetting);
        log.info("Saved app setting: {} (enabled: {})", appSetting.getName(), appSetting.isEnabled());
    }

    private String getAppSettingName(Class<?> appsettingType) {
        String suffix = "AppSetting";

        String name = appsettingType.getSimpleName();
        if (name.endsWith(suffix)) {
            name = name.substring(0, name.length() - suffix.length());
        }
        return name;
    }

    public void delete(Class<? extends AppSetting> appsettingType) {
        AppSetting appSetting = get(appsettingType);
        store.delete(appSetting);
        log.info("Deleted app setting: {}", appSetting.getName());
    }

    /**
     * Enables the app setting of the given type.
     *
     * @param appsettingType
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public void enable(Class<? extends AppSetting> appsettingType) {
        AppSetting appSetting = get(appsettingType);

        appSetting.setEnabled(true);
        store.save(appSetting);
        log.info("Enabled app setting: {}", appSetting.getName());
    }

    /**
     * Disables the app setting of the given type.
     *
     * @param type
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public void disable(Class<? extends AppSetting> type) {
        AppSetting appSetting = get(type);

        appSetting.setEnabled(false);
        store.save(appSetting);
        log.info("Disabled app setting: {}", appSetting.getName());
    }

    /**
     * Get the app setting of the given type.
     * @param appsettingType
     * @return the app setting of the given appsettingType.
     *
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public AppSetting get(Class<? extends AppSetting> appsettingType) {
        log.debug("Getting app setting by appsettingType: {}", appsettingType.getSimpleName());
        return get(getAppSettingName(appsettingType));
    }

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
     * Find alle app settings.
     * @return a list of all app settings available, enabled or disabled.
     */
    public List<AppSetting> list() {
        return store.findAll();
    }

    public boolean isEnabled(Class<? extends AppSetting> appsettingType) {
        AppSetting appSetting = get(appsettingType);
        return appSetting.isEnabled();
    }

    /**
     * Update the app setting's parameters.
     * @param parameters the new parameters.
     *
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public <T extends Parameters> void updateParameters(Class<? extends AppSetting> appsettingType, T parameters) {
        if (parameters == null) throw new IllegalArgumentException("parameters cannot be null");
        AppSetting appSetting = get(appsettingType);

        appSetting.setParameters(parameters);
        store.save(appSetting);
    }
}
