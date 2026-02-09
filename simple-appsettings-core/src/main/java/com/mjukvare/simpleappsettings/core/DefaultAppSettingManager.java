package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;
import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Default implementation of {@link AppSettingManager} that uses a {@link SettingsStore} for persistence.
 */
public class DefaultAppSettingManager implements AppSettingManager {
    private static final Logger log = LoggerFactory.getLogger(DefaultAppSettingManager.class);
    private AppSettingEvents events = new AppSettingEvents();
    private final SettingsStore store;

    /**
     * Create a new DefaultAppSettingManager with the given store.
     *
     * @param store the store to use for persistence
     */
    public DefaultAppSettingManager(SettingsStore store) {
        this.store = store;
        log.debug("DefaultAppSettingManager initialized with store: {}", store.getClass().getSimpleName());
    }

    @Override
    public void setEvents(AppSettingEvents events) {
        this.events = events != null ? events : new AppSettingEvents();
    }

    @Override
    public <T extends AppSetting> void save(T setting) {
        String settingName = setting.getName();
        log.debug("Attempting to save app setting: {}", settingName);

        if (store.find(settingName).isPresent()) {
            log.warn("App setting '{}' already exists in store", settingName);
            throw new AlreadyExistsException(setting);
        }

        store.save(setting);
        log.info("Saved app setting: {}", settingName);

        events.invokeCreated(new OnCreatedContext(setting));
    }

    @Override
    public <T extends AppSetting> void update(T setting) {
        String settingName = setting.getName();
        log.debug("Attempting to update app setting: {}", settingName);

        if (store.find(settingName).isEmpty()) {
            log.warn("App setting '{}' not found for update", settingName);
            throw new MissingAppSettingException(settingName);
        }

        store.save(setting);
        log.info("Updated app setting: {}", settingName);

        events.invokeUpdated(new OnUpdatedContext(setting));
        events.invokeFeatureToggle(setting);
    }

    @Override
    public void delete(Class<? extends AppSetting> settingType) {
        AppSetting setting = get(settingType);
        store.delete(setting);
        log.info("Deleted app setting: {}", setting.getName());
        events.invokeDeleted(new OnDeletedContext(setting));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends AppSetting> T get(Class<T> settingType) {
        String settingName = getSettingName(settingType);
        log.debug("Getting app setting by type: {}", settingType.getSimpleName());

        Optional<AppSetting> optional = store.find(settingName);
        if (optional.isEmpty()) {
            log.warn("App setting not found: {}", settingName);
            throw new MissingAppSettingException(settingName);
        }

        log.trace("Found app setting: {}", settingName);
        return (T) optional.get();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends AppSetting> Optional<T> find(Class<T> settingType) {
        String settingName = getSettingName(settingType);
        log.debug("Finding app setting by type: {}", settingType.getSimpleName());

        return store.find(settingName).map(setting -> (T) setting);
    }

    @Override
    public AppSetting get(String settingName) {
        log.debug("Getting app setting by name: {}", settingName);
        Optional<AppSetting> optional = store.find(settingName);
        if (optional.isEmpty()) {
            log.warn("App setting not found: {}", settingName);
            throw new MissingAppSettingException(settingName);
        }

        log.trace("Found app setting: {}", settingName);
        return optional.get();
    }

    @Override
    public List<AppSetting> list() {
        return store.findAll();
    }
}