package com.mjukvare.simpleappsettings.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to specify the AppSetting type for an enum constant.
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * public enum Settings {
 *     @SettingType(FeatureFlag.class)
 *     DARK_MODE,
 *
 *     @SettingType(RateLimit.class)
 *     RATE_LIMIT;
 * }
 * }</pre>
 *
 * This annotation works as a link between an app setting (or feature flag)
 * name and its type. The {@link AppSettingManager} will use this information at runtime.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface SettingType {
    /**
     * The AppSetting type associated with this enum constant.
     */
    Class<? extends AppSetting> value();
}