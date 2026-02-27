package com.mjukvare.simpleappsettings.springcontroller.autoconfig;

import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.springcontroller.controllers.AppsettingsController;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration for simple-appsettings REST controllers.
 * Automatically registers the AppsettingsController when this library is on the classpath.
 */
@AutoConfiguration
@EnableConfigurationProperties(ControllerProperties.class)
public class AppSettingsControllerAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AppsettingsController appsettingsController(AppSettingManager manager) {
        return new AppsettingsController(manager);
    }
}
