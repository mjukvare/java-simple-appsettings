package com.mjukvare.simpleappsettings.springjpa;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springjpa.exceptions.EntityConversionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of {@link SettingsStore}.
 * Persists app settings to a database using Spring Data JPA.
 * Uses Jackson for JSON serialization/deserialization of app settings.
 */
@Component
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

    private AppSetting toAppSetting(AppSettingEntity entity) {
        try {
            Class<?> appSettingClass = Class.forName(entity.getType());
            return (AppSetting) objectMapper.readValue(entity.getData(), appSettingClass);
        } catch (ClassNotFoundException | JsonProcessingException e) {
            log.error("Failed to convert AppSettingEntity to AppSetting: {}", entity.getName(), e);
            throw new EntityConversionException(entity.getName(), e);
        }
    }

    private AppSettingEntity toEntity(AppSetting appSetting) {
        try {
            String json = objectMapper.writeValueAsString(appSetting);
            return new AppSettingEntity(
                    appSetting.getName(),
                    appSetting.getClass().getName(),
                    json
            );
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize AppSetting to JSON: {}", appSetting.getName(), e);
            throw new IllegalArgumentException("Failed to serialize app setting", e);
        }
    }
}