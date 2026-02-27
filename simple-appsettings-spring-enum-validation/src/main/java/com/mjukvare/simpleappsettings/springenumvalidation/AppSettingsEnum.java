package com.mjukvare.simpleappsettings.springenumvalidation;

/**
 * Represents a registered settings enum for startup validation.
 *
 * <p>The preferred way to register enums is via {@link EnableAppSettingEnumValidation}
 * on your application class, which handles registration automatically:
 *
 * <pre>{@code
 *  @SpringBootApplication
 *  @EnableAppSettingEnumValidation(Settings.class)
 *  public class MyApplication { ... }
 * }
 * </pre>
 *
 * <p>For programmatic registration (e.g. in tests), beans of this type can be declared
 * directly using {@link #of(Class)}:
 *
 * <pre>{@code
 *  @Bean
 *  AppSettingsEnum mySettings() {
 *      return AppSettingsEnum.of(Settings.class);
 *  }
 * }
 * </pre>
 *
 * <p>The validator will warn at startup if any enum constant is missing {@code @SettingType}
 * or has not yet been saved to the store.
 */
public final class AppSettingsEnum {

    private final Class<? extends Enum<?>> enumClass;

    private AppSettingsEnum(Class<? extends Enum<?>> enumClass) {
        this.enumClass = enumClass;
    }

    /**
     * Creates a new AppSettingsEnum instance for the given enum class.
     * @param enumClass the enum class
     * @return a new AppSettingsEnum instance
     */
    public static AppSettingsEnum of(Class<? extends Enum<?>> enumClass) {
        if (!enumClass.isEnum()) {
            throw new IllegalArgumentException("%s is not an enum".formatted(enumClass.getName()));
        }
        return new AppSettingsEnum(enumClass);
    }

    /**
     * The enum class that this AppSettingEnum represents.
     * @return the enum class
     */
    public Class<? extends Enum<?>> enumClass() {
        return enumClass;
    }
}