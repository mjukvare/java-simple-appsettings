package com.mjukvare.simpleappsettings.core;

/**
 * Marker interface for feature flag settings.
 *
 * <p>Feature flags are toggleable settings that can be enabled or disabled.
 * Implement this interface to define your own feature flags:</p>
 *
 * <pre>{@code
 * @SettingType("dark-mode")
 * public record DarkMode(boolean enabled) implements FeatureFlag {
 *     @Override
 *     public String getDescription() {
 *         return "Enable dark mode UI theme";
 *     }
 * }
 *
 * @SettingType("new-checkout")
 * public record NewCheckout(boolean enabled) implements FeatureFlag {}
 * }</pre>
 *
 * <p>Usage:</p>
 * <pre>{@code
 * // Save a feature flag
 * manager.save(new DarkMode(true));
 *
 * // Check if enabled
 * DarkMode darkMode = manager.get(DarkMode.class);
 * if (darkMode.enabled()) {
 *     // feature is enabled
 * }
 * }</pre>
 */
public interface FeatureFlag extends AppSetting {

    /**
     * Returns whether this feature flag is enabled.
     *
     * @return true if the feature is enabled, false otherwise
     */
    boolean enabled();
}
