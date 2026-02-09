package com.mjukvare.simpleappsettings.core;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to specify a stable identifier for an AppSetting.
 * This identifier should remain constant even if the class is renamed or moved to a different package.
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * @SettingType("feature-flag")
 * public record FeatureFlag(boolean enabled) implements AppSetting { }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface SettingType {
    /**
     * The stable identifier for this setting type.
     * Should be lowercase with hyphens (kebab-case) for consistency.
     *
     * @return the setting type identifier
     */
    String value();
}