package com.mjukvare.simpleappsettings.core;

/**
 * A feature flag represented as a simple on/off switch.
 *
 * <p>Feature flags are intentionally minimal — they carry no configuration beyond
 * their enabled state. Annotate enum constants with {@code @SettingType(FeatureFlag.class)}
 * to declare them:
 *
 * <pre>{@code
 *  public enum Settings {
 *      @SettingType(FeatureFlag.class)
 *      DARK_MODE,
 *
 *      @SettingType(FeatureFlag.class)
 *      NEW_CHECKOUT
 *  }
 * }
 * </pre>
 *
 * <p>Saving, toggling, and checking state via {@link AppSettingManager}:
 *
 * <pre><code>
 *  manager.save(Settings.DARK_MODE, new FeatureFlag(false));
 *
 *  manager.toggle(Settings.DARK_MODE, true);
 *
 *  if (manager.enabled(Settings.DARK_MODE)) {
 *      // feature is active
 *  }
 * </code></pre>
 */
public record FeatureFlag(boolean enabled) implements AppSetting {
    public FeatureFlag toggle() {
        return new FeatureFlag(!enabled);
    }

    public FeatureFlag toggle(boolean newEnableState) {
        return new FeatureFlag(newEnableState);
    }
}