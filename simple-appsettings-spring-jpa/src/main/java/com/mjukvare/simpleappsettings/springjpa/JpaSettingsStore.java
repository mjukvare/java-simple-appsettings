package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AbstractAppSetting;
import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springjpa.exceptions.EntityConversionException;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of {@link SettingsStore}.
 * Persists app settings to a database using Spring Data JPA.
 */
@Component
public class JpaSettingsStore implements SettingsStore {
    private static final Logger log = LoggerFactory.getLogger(JpaSettingsStore.class);
    private static final Objenesis objenesis = new ObjenesisStd();

    private final AppSettingRepository repository;

    public JpaSettingsStore(AppSettingRepository repository) {
        this.repository = repository;
        log.debug("JpaSettingsStore initialized");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppSetting> findAll() {
        log.debug("Finding all app settings");
        List<AppSetting> settings = repository.findAll().stream()
                .map(this::toAppSetting)
                .toList();

        log.debug("Found {} app settings", settings.size());
        return settings;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AppSetting> find(String name) {
        log.debug("Finding app setting by name: {}", name);
        Optional<AppSetting> result = repository.findById(name).map(this::toAppSetting);

        log.trace("App setting '{}' found: {}", name, result.isPresent());
        return result;
    }

    @Override
    @Transactional
    public void save(AppSetting appSetting) {
        log.debug("Saving app setting to database: {}", appSetting.getName());
        AppSettingEntity entity = toEntity(appSetting);
        repository.save(entity);
        log.trace("Persisted app setting entity: {}", appSetting.getName());
    }

    @Override
    @Transactional
    public void delete(AppSetting appSetting) {
        if (appSetting != null && appSetting.getName() != null) {
            log.debug("Deleting app setting from database: {}", appSetting.getName());
            repository.deleteById(appSetting.getName());
            log.trace("Deleted app setting entity: {}", appSetting.getName());
        }
    }

    /**
     * This method relies heavily on reflection to instantiate the app setting class.
     */
    private AppSetting toAppSetting(AppSettingEntity entity) {
        try {
            Class<?> appSettingClass = Class.forName(entity.getType());
            AbstractAppSetting<?> appSetting = (AbstractAppSetting<?>) objenesis.newInstance(appSettingClass);

            setField(appSetting, "name", entity.getName());
            setField(appSetting, "description", entity.getDescription());
            setField(appSetting, "enabled", entity.isEnabled());
            setField(appSetting, "parameters", entity.getParameters());

            return appSetting;
        } catch (Exception e) {
            log.error("Failed to convert AppSettingEntity to AppSetting", e);
            throw new EntityConversionException(entity);
        }
    }

    private void setField(AbstractAppSetting<?> appSetting, String fieldName, Object value) {
        Field field = ReflectionUtils.findField(AbstractAppSetting.class, fieldName);
        if (field != null) {
            ReflectionUtils.makeAccessible(field);
            ReflectionUtils.setField(field, appSetting, value);
        }
    }

    private AppSettingEntity toEntity(AppSetting appSetting) {
        return new AppSettingEntity(
                appSetting.getName(),
                appSetting.getDescription(),
                appSetting.isEnabled(),
                appSetting.getClass().getName(), // Store the fully qualified class name
                appSetting.getRawParameters()
        );
    }
}
