package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;
import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

public class DefaultAppSettingManager implements AppSettingManager {
    private static final Logger log = LoggerFactory.getLogger(DefaultAppSettingManager.class);

    private final AppSettingEvents events;
    private final SettingsStore store;

    public DefaultAppSettingManager(SettingsStore store) {
        this(store, new AppSettingEvents());
    }

    public DefaultAppSettingManager(SettingsStore store, AppSettingEvents events) {
        this.store = store;
        this.events = events;
    }

    @Override
    public <T extends AppSetting> void save(Enum<?> key, T setting) {
        String name = key.name();
        log.debug("Attempting to save app setting: {}", name);

        if (store.exists(name)) {
            log.warn("App setting '{}' already exists", name);
            throw new AlreadyExistsException(name);
        }

        store.save(name, setting);
        log.debug("Saved app setting: {}", name);
        events.invokeCreated(new OnCreatedContext(name, setting));
    }

    @Override
    public <T extends AppSetting> void update(Enum<?> key, T setting) {
        String name = key.name();
        log.debug("Attempting to update app setting: {}", name);

        if (!store.exists(name)) {
            log.warn("App setting '{}' not found for update", name);
            throw new MissingAppSettingException(name);
        }

        store.save(name, setting);
        log.debug("Updated app setting: {}", name);
        events.invokeUpdated(new OnUpdatedContext(name, setting));
        events.invokeFeatureToggle(name, setting);
    }

    @Override
    public void delete(Enum<?> key) {
        String name = key.name();
        AppSetting setting = get(key);
        store.delete(name);
        log.debug("Deleted app setting: {}", name);
        events.invokeDeleted(new OnDeletedContext(name, setting));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends AppSetting> T get(Enum<?> key) {
        String name = key.name();
        Class<T> type = (Class<T>) settingTypeOf(key);
        log.debug("Getting app setting: {}", name);

        return store.find(name, type)
                .orElseThrow(() -> new MissingAppSettingException(name));
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends AppSetting> Optional<T> find(Enum<?> key) {
        String name = key.name();
        Class<T> type = (Class<T>) settingTypeOf(key);
        log.debug("Finding app setting: {}", name);

        return store.find(name, type);
    }

    @Override
    public boolean enabled(Enum<?> key) {
        Class<? extends AppSetting> type = settingTypeOf(key);
        if (!FeatureFlag.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException("%s is not annotated with a FeatureFlag type".formatted(key.name()));
        }

        Optional<Boolean> feature = store.find(key.name(), FeatureFlag.class)
                .map(FeatureFlag::enabled);

        if (feature.isEmpty()) {
            log.warn("Feature flag '{}' not found, returning false (disabled feature)", key.name());
        }
        return feature.orElse(false);
    }

    @Override
    public void toggle(Enum<?> key, boolean enabled) {
        Class<? extends AppSetting> type = settingTypeOf(key);
        if (!FeatureFlag.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException("%s is not annotated with a FeatureFlag type".formatted(key.name()));
        }

        toggle(key.name(), enabled);
    }

    @Override
    public void toggle(String name, boolean enabled) {
        log.debug("Toggling feature flag: {}", name);
        FeatureFlag current = store.find(name, FeatureFlag.class)
                .orElseThrow(() -> new MissingAppSettingException(name));

        FeatureFlag toggled = current.toggle(enabled);
        store.save(name, toggled);
        log.debug("Toggled feature flag '{}' to {}", name, toggled.enabled());
        events.invokeFeatureToggle(name, toggled);
    }

    @Override
    public List<AppSettingInfo> list() {
        return store.listAll();
    }

    private Class<? extends AppSetting> settingTypeOf(Enum<?> key) {
        Field field;
        try {
            field = key.getDeclaringClass().getField(key.name());
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException("Could not reflect enum constant: " + key.name(), e);
        }

        SettingType annotation = field.getAnnotation(SettingType.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Enum constant %s.%s is not annotated with @SettingType"
                            .formatted(key.getDeclaringClass().getSimpleName(), key.name())
            );
        }
        return annotation.value();
    }
}