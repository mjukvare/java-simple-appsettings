package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingInfo;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springjpa.exceptions.EntityConversionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of {@link SettingsStore}.
 * Persists app settings to a database using Spring Data JPA.
 * Uses Jackson for JSON serialization/deserialization of app settings.
 */
public class JpaSettingsStore implements SettingsStore {
    private static final Logger log = LoggerFactory.getLogger(JpaSettingsStore.class);

    private final AppSettingRepository repository;
    private final ObjectMapper objectMapper;

    public JpaSettingsStore(AppSettingRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        log.debug("JpaSettingsStore initialized");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppSettingInfo> listAll() {
        log.debug("Listing all app settings");
        List<AppSettingInfo> settings = repository.findAll().stream()
                .map(entity -> new AppSettingInfo(entity.getName()))
                .toList();

        log.debug("Found {} app settings", settings.size());
        return settings;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(String name) {
        log.debug("Checking if app setting exists: {}", name);
        return repository.existsById(name);
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends AppSetting> Optional<T> find(String name, Class<T> type) {
        log.debug("Finding app setting by name: {} with type: {}", name, type.getSimpleName());
        Optional<T> result = repository.findById(name).map(entity -> toAppSetting(entity, type));

        log.trace("App setting '{}' found: {}", name, result.isPresent());
        return result;
    }

    @Override
    @Transactional
    public void save(String name, AppSetting appSetting) {
        log.debug("Saving app setting to database: {}", name);
        AppSettingEntity entity = toEntity(name, appSetting);
        repository.save(entity);
        log.trace("Persisted app setting entity: {}", name);
    }

    @Override
    @Transactional
    public void delete(String name) {
        log.debug("Deleting app setting from database: {}", name);
        repository.deleteById(name);
        log.trace("Deleted app setting entity: {}", name);
    }

    private <T extends AppSetting> T toAppSetting(AppSettingEntity entity, Class<T> type) {
        try {
            return objectMapper.readValue(entity.getData(), type);
        } catch (JacksonException e) {
            log.error("Failed to convert AppSettingEntity to AppSetting: {}", entity.getName(), e);
            throw new EntityConversionException(entity.getName(), e);
        }
    }

    private AppSettingEntity toEntity(String name, AppSetting appSetting) {
        try {
            String json = objectMapper.writeValueAsString(appSetting);
            return new AppSettingEntity(name, json);
        } catch (JacksonException e) {
            log.error("Failed to serialize AppSetting to JSON: {}", name, e);
            throw new IllegalArgumentException("Failed to serialize app setting", e);
        }
    }
}