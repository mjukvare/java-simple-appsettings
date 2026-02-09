package com.mjukvare.simpleappsettings.core;

/**
 * Represents a persistable application setting.
 *
 * <p>Define settings as records implementing this interface. Use {@link AppSettingManager}
 * to save, retrieve, update, and delete settings.</p>
 *
 * <h2>Defining a setting</h2>
 * <pre>{@code
 * @SettingType("rate-limit")
 * public record RateLimit(int maxRequests, Duration window) implements AppSetting {
 *     @Override
 *     public String getDescription() {
 *         return "API rate limiting configuration";
 *     }
 * }
 * }</pre>
 *
 * <h2>Using settings</h2>
 * <pre>{@code
 * // Save a setting
 * manager.save(new RateLimit(100, Duration.ofMinutes(1)));
 *
 * // Retrieve a setting
 * RateLimit rateLimit = manager.get(RateLimit.class);
 * int max = rateLimit.maxRequests();
 *
 * // Update a setting
 * manager.update(new RateLimit(200, Duration.ofMinutes(1)));
 *
 * // Delete a setting
 * manager.delete(RateLimit.class);
 * }</pre>
 *
 * <p>The setting name is derived from the {@link SettingType} annotation if present,
 * otherwise falls back to the simple class name.</p>
 *
 * @see AppSettingManager
 * @see SettingType
 * @see FeatureFlag
 */
public interface AppSetting {

    /**
     * Returns the name (identifier) of this app setting.
     * <p>By default, uses the {@link SettingType} annotation value if present,
     * otherwise falls back to the simple class name.</p>
     *
     * <b>The name should be unique across all app settings.</b>
     *
     * @return the name of this app setting
     */
    default String getName() {
        SettingType annotation = getClass().getAnnotation(SettingType.class);
        return annotation != null ? annotation.value() : getClass().getSimpleName();
    }

    /**
     * Returns a human-readable description for this app setting.
     * Override this method to provide a meaningful description.
     *
     * @return a description for this app setting, empty string by default
     */
    default String getDescription() {
        return "";
    }
}