package com.mjukvare.simpleappsettings.core;

/**
 * Marker interface for persistable application settings.
 *
 * <p>Define settings as records implementing this interface. Use {@link AppSettingManager}
 * to save, retrieve, update, and delete settings via enum keys annotated with {@link SettingType}.</p>
 *
 * <h2>Defining a setting</h2>
 * <pre>{@code
 * public record RateLimit(int maxRequests, Duration window) implements AppSetting {}
 * }</pre>
 *
 * <h2>Defining enum keys</h2>
 * <pre>{@code
 * public enum Settings {
 *     @SettingType(RateLimit.class)
 *     RATE_LIMIT;
 * }
 * }</pre>
 *
 * <h2>Using settings</h2>
 * <pre>{@code
 * manager.save(Settings.RATE_LIMIT, new RateLimit(100, Duration.ofMinutes(1)));
 * RateLimit rateLimit = manager.get(Settings.RATE_LIMIT);
 * manager.update(Settings.RATE_LIMIT, new RateLimit(200, Duration.ofMinutes(1)));
 * manager.delete(Settings.RATE_LIMIT);
 * }</pre>
 *
 * @see AppSettingManager
 * @see SettingType
 * @see FeatureFlag
 */
public interface AppSetting {
}