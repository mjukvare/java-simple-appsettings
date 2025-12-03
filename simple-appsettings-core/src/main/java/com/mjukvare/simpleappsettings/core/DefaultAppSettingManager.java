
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
public class DefaultAppSettingManager implements AppSettingManager {
    private static final Logger log = LoggerFactory.getLogger(DefaultAppSettingManager.class);
    private AppSettingEvents events = new AppSettingEvents();

    /**
     * Create a new AppSettingManager with the given store.
     * @param store the store to use for persistence.
     */
    public DefaultAppSettingManager(SettingsStore store) {
        this.store = store;
        log.debug("AppSettingsManager initialized with store: {}", store.getClass().getSimpleName());
    }

    private final SettingsStore store;

    /**
     * {@inheritDoc}
     */
    @Override
    public void setEvents(AppSettingEvents events) {
        this.events = events != null ? events : new AppSettingEvents();
    }

    /**
     * {@inheritDoc}
     * <p>
     * The app setting's name is automatically set to the class name of the given app setting type.
     * If the name contains 'AppSetting' it is removed from the name.
     * </p>
     *
     * @param appSetting the new app setting.
     * @throws AlreadyExistsException if the app setting already exists in the store.
     */
    @Override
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
     * {@inheritDoc}
     */
    @Override
    public void delete(Class<? extends AppSetting> appsettingType) {
        AppSetting appSetting = get(appsettingType);
        store.delete(appSetting);
        log.info("Deleted app setting: {}", appSetting.getName());
        events.invokeDeleted(new OnDeletedContext(appSetting));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void enable(Class<? extends AppSetting> appsettingType) {
        log.debug("Enabling app setting: {}", appsettingType.getSimpleName());
        AppSetting appSetting = get(appsettingType);

        appSetting.enable();
        store.save(appSetting);
        log.info("Enabled app setting: {}", appSetting.getName());
        events.invokeEnabled(new OnEnabledContext(appSetting));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void disable(Class<? extends AppSetting> type) {
        log.debug("Disabling app setting: {}", type.getSimpleName());
        AppSetting appSetting = get(type);

        appSetting.disable();
        store.save(appSetting);
        log.info("Disabled app setting: {}", appSetting.getName());
        events.invokeDisabled(new OnDisabledContext(appSetting));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AppSetting get(Class<? extends AppSetting> appsettingType) {
        log.debug("Getting app setting by appsettingType: {}", appsettingType.getSimpleName());
        return get(getAppSettingName(appsettingType));
    }

    /**
     * {@inheritDoc}
     */
    @Override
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
     * {@inheritDoc}
     */
    @Override
    public List<AppSetting> list() {
        return store.findAll();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEnabled(Class<? extends AppSetting> appsettingType) {
        AppSetting appSetting = get(appsettingType);
        return appSetting.isEnabled();
    }

    /**
     * {@inheritDoc}
     *
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    @Override
    public <T extends Parameters> void updateParameters(Class<? extends AppSetting> appsettingType, T parameters) {
        if (parameters == null) throw new IllegalArgumentException("parameters cannot be null");
        AppSetting appSetting = get(appsettingType);

        appSetting.setParameters(parameters);
        store.save(appSetting);
        events.invokeParametersUpdated(new OnParametersUpdatedContext(appSetting));
    }

}
