package com.mjukvare.simpleappsettings.springenumvalidation.autoconfig;

import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springenumvalidation.AppSettingsEnum;
import com.mjukvare.simpleappsettings.springenumvalidation.AppSettingsEnumValidator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * Auto-configuration for the simple-appsettings enum configuration validator.
 */
@AutoConfiguration
public class AppSettingsEnumValidationAutoConfiguration {

    /**
     * Creates the AppSettingsEnumValidator bean.
     * @param store the backing store for app settings
     * @param enums the list of AppSettingsEnum instances to validate
     * @return the AppSettingsEnumValidator bean
     */
    @Bean
    public AppSettingsEnumValidator appSettingsEnumValidator(SettingsStore store, List<AppSettingsEnum> enums) {
        return new AppSettingsEnumValidator(store, enums);
    }
}