package com.mjukvare.simpleappsettings.core;

import java.util.List;
import java.util.Optional;

/**
 * Persistence API for app settings.
 *
 * <p>Implementations are responsible for storing and retrieving {@link AppSetting} values
 * by name. The JPA-backed implementation is provided by the
 * {@code simple-appsettings-spring-jpa} module and is registered automatically via
 * Spring Boot auto-configuration.
 *
 * <p>Consumers should interact with settings through {@link AppSettingManager} rather
 * than this interface directly. Implement this interface only to provide a custom
 * backing store.
 */
public interface SettingsStore {

    /**
     * Returns lightweight info objects for all persisted settings.
     */
    List<AppSettingInfo> listAll();

    /**
     * Returns {@code true} if a setting with the given name exists in the store.
     *
     * @param name the setting name
     */
    boolean exists(String name);

    /**
     * Finds the setting with the given name and deserializes it to the specified type.
     * Returns empty if no setting with that name exists.
     *
     * @param name the setting name
     * @param type the expected concrete type
     */
    <T extends AppSetting> Optional<T> find(String name, Class<T> type);

    /**
     * Persists the given setting under the specified name, overwriting any existing value.
     *
     * @param name    the setting name
     * @param setting the setting value to store
     */
    void save(String name, AppSetting setting);

    /**
     * Removes the setting with the given name. No-op if it does not exist.
     *
     * @param name the setting name
     */
    void delete(String name);
}
