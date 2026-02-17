package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingInfo;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springjpa.exceptions.EntityConversionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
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
                .map(this::toAppSettingInfo)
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
    public void save(AppSetting appSetting) {
        log.debug("Saving app setting to database: {}", appSetting.getName());
        AppSettingEntity entity = toEntity(appSetting);
        repository.save(entity);
        log.trace("Persisted app setting entity: {}", appSetting.getName());
    }

    @Override
    @Transactional
    public void delete(AppSetting appSetting) {
        if (appSetting == null) {
            log.warn("Attempted to delete null app setting. Will do nothing.");
            return;
        }
        if (appSetting.getName() == null) {
            log.warn("Attempted to delete app setting with null name. Will do nothing.");
            return;
        }

        log.debug("Deleting app setting from database: {}", appSetting.getName());
        repository.deleteById(appSetting.getName());
        log.trace("Deleted app setting entity: {}", appSetting.getName());
    }

    private AppSettingInfo toAppSettingInfo(AppSettingEntity entity) {
        String description = "";
        try {
            JsonNode node = objectMapper.readTree(entity.getData());
            JsonNode descNode = node.get("description");
            if (descNode != null && descNode.isString()) {
                description = descNode.asString();
            }
        } catch (JacksonException e) {
            log.warn("Failed to parse description from app setting '{}': {}", entity.getName(), e.getMessage());
        }
        return new AppSettingInfo(entity.getName(), description);
    }

    private <T extends AppSetting> T toAppSetting(AppSettingEntity entity, Class<T> type) {
        try {
            return objectMapper.readValue(entity.getData(), type);
        } catch (JacksonException e) {
            log.error("Failed to convert AppSettingEntity to AppSetting: {}", entity.getName(), e);
            throw new EntityConversionException(entity.getName(), e);
        }
    }

    private AppSettingEntity toEntity(AppSetting appSetting) {
        try {
            String json = objectMapper.writeValueAsString(appSetting);
            return new AppSettingEntity(appSetting.getName(), json);
        } catch (JacksonException e) {
            log.error("Failed to serialize AppSetting to JSON: {}", appSetting.getName(), e);
            throw new IllegalArgumentException("Failed to serialize app setting", e);
        }
    }
}