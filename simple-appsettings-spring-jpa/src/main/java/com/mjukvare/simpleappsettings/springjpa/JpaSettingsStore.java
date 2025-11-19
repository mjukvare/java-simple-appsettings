package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.Parameters;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * JPA implementation of {@link SettingsStore}.
 * Persists app settings to a database using Spring Data JPA.
 */
@Component
public class JpaSettingsStore implements SettingsStore {

    private final AppSettingRepository repository;

    public JpaSettingsStore(AppSettingRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AppSetting<Parameters>> findAll() {
        return repository.findAll().stream()
                .map(this::toAppSetting)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public <T extends Parameters> Optional<AppSetting<T>> find(String name) {
        return repository.findById(name)
                .map(this::toAppSetting);
    }

    @Override
    @Transactional
    public <T extends Parameters> void save(AppSetting<T> appSetting) {
        AppSettingEntity entity = toEntity(appSetting);
        repository.save(entity);
    }

    @Override
    @Transactional
    public void delete(AppSetting<?> appSetting) {
        if (appSetting != null && appSetting.getName() != null) {
            repository.deleteById(appSetting.getName());
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends Parameters> AppSetting<T> toAppSetting(AppSettingEntity entity) {
        return (AppSetting<T>) new AppSetting<>(
                entity.getParameters(),
                entity.isEnabled(),
                entity.getDescription());
    }

    private <T extends Parameters> AppSettingEntity toEntity(AppSetting<T> appSetting) {
        return new AppSettingEntity(
                appSetting.getName(),
                appSetting.getDescription(),
                appSetting.isEnabled(),
                appSetting.getParameters()
        );
    }
}
