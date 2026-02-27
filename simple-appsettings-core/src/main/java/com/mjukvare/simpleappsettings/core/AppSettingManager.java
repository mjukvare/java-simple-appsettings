package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;

import java.util.List;
import java.util.Optional;

/**
 * Provides the interface for managing app settings via enum keys.
 */
public interface AppSettingManager {

    /**
     * Configures the event handlers to be invoked on setting lifecycle changes.
     *
     * <p>Replaces any previously configured events. Passing {@code null} resets
     * to a no-op default, meaning no handlers will be invoked.
     *
     * @param events the event configuration to use, or {@code null} to reset
     * @see AppSettingEvents
     */
    void setEvents(AppSettingEvents events);

    /**
     * Save an app setting. Throws if a setting with the same name already exists.
     */
    <T extends AppSetting> void save(Enum<?> key, T setting);

    /**
     * Update an existing app setting. Throws if the setting does not exist.
     *
     * @throws MissingAppSettingException if the setting does not exist
     */
    <T extends AppSetting> void update(Enum<?> key, T setting);

    /**
     * Delete the app setting identified by the given key.
     */
    void delete(Enum<?> key);

    /**
     * Get the app setting for the given key.
     *
     * @throws MissingAppSettingException if the setting does not exist
     */
    <T extends AppSetting> T get(Enum<?> key);

    /**
     * Find the app setting for the given key, returning empty if not found.
     */
    <T extends AppSetting> Optional<T> find(Enum<?> key);

    /**
     * Returns true if the feature flag identified by the given key is enabled.
     * Returns false if the flag is disabled or has not been saved yet.
     *
     * @throws IllegalArgumentException if the key is not annotated with a FeatureFlag type
     */
    boolean enabled(Enum<?> key);

    /**
     * Toggle a feature flag by enum key.
     *
     * @throws MissingAppSettingException if the feature flag does not exist
     * @throws IllegalArgumentException   if the key does not reference a FeatureFlag type
     */
    void toggle(Enum<?> key, boolean enabled);

    /**
     * Toggle a feature flag by name. Used internally by the REST controller.
     *
     * @throws MissingAppSettingException if the feature flag does not exist
     */
    void toggle(String name, boolean enabled);

    /**
     * List all persisted settings as lightweight info objects.
     */
    List<AppSettingInfo> list();
}