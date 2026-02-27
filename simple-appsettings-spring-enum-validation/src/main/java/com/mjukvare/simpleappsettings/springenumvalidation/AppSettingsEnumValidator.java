package com.mjukvare.simpleappsettings.springenumvalidation;

import com.mjukvare.simpleappsettings.core.SettingType;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Validates registered settings enums after all Spring beans have been initialized.
 *
 * <p>For each registered enum, validates every constant and warns if:
 * <ul>
 *   <li>The constant is not annotated with {@code @SettingType}</li>
 *   <li>The setting has not yet been saved to the store</li>
 * </ul>
 */
public class AppSettingsEnumValidator implements SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(AppSettingsEnumValidator.class);

    private final SettingsStore store;
    private final List<AppSettingsEnum> registrations;

    public AppSettingsEnumValidator(SettingsStore store, List<AppSettingsEnum> registrations) {
        this.store = store;
        this.registrations = registrations;
    }

    /**
     * Validates all registered enums after all Spring beans have been initialized.
     */
    @Override
    public void afterSingletonsInstantiated() {
        log.info("simple-appsettings: checking {} registered settings enum(s)", registrations.size());

        int missingAnnotations = 0;
        int missingInStore = 0;

        for (AppSettingsEnum registration : registrations) {
            CheckResult result = checkEnum(registration.enumClass());
            missingAnnotations += result.missingAnnotations();
            missingInStore += result.missingInStore();
        }

        if (missingAnnotations == 0 && missingInStore == 0) {
            log.info("simple-appsettings: enum check passed — all constants are correctly configured");
        } else {
            log.warn("simple-appsettings: enum check completed with warnings — {} constant(s) missing @SettingType, {} setting(s) not yet in store",
                    missingAnnotations, missingInStore);
        }
    }

    private CheckResult checkEnum(Class<? extends Enum<?>> enumClass) {
        Enum<?>[] constants = enumClass.getEnumConstants();
        log.debug("simple-appsettings: checking {} constant(s) in {}", constants.length, enumClass.getSimpleName());

        int missingAnnotations = 0;
        int missingInStore = 0;

        for (Enum<?> constant : constants) {
            Field field;
            try {
                field = enumClass.getField(constant.name());
            } catch (NoSuchFieldException e) {
                // Cannot happen for enum constants
                continue;
            }

            SettingType annotation = field.getAnnotation(SettingType.class);
            if (annotation == null) {
                log.warn("simple-appsettings: {}.{} is missing @SettingType — this constant will be ignored by the library",
                        enumClass.getSimpleName(), constant.name());
                missingAnnotations++;
                continue;
            }

            if (!store.exists(constant.name())) {
                log.warn("simple-appsettings: setting '{}' ({}) is defined in {} but has not yet been saved to the store",
                        constant.name(), annotation.value().getSimpleName(), enumClass.getSimpleName());
                missingInStore++;
            }
        }

        return new CheckResult(missingAnnotations, missingInStore);
    }

    private record CheckResult(int missingAnnotations, int missingInStore) {}
}