package com.mjukvare.simpleappsettings.springenumvalidation;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * Enables startup validation of one or more settings enums.
 *
 * <p>Place on any {@code @Configuration} class or your main application class.
 * Single enum:
 *
 * <pre>{@code
 *  @SpringBootApplication
 *  @EnableAppSettingEnumValidation(Settings.class)
 *  public class MyApplication { ... }
 * }
 * </pre>
 *
 * Multiple enums:
 *
 * <pre>{@code
 *  @SpringBootApplication
 *  @EnableAppSettingEnumValidation( {Settings.class, OtherSettings.class} )
 *  public class MyApplication { ... }
 * }
 * </pre>
 *
 * <p>After all beans are initialized, each enum constant is checked for:
 * <ul>
 *   <li>A present {@code @SettingType} annotation</li>
 *   <li>A corresponding entry in the settings store</li>
 * </ul>
 * Warnings are logged for any violations. The application always starts regardless.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(AppSettingsEnumValidatorRegistrar.class)
public @interface EnableAppSettingEnumValidation {

    /**
     * The enum class(es) to validate.
     * @return the enum class(es)
     */
    Class<?>[] value();
}