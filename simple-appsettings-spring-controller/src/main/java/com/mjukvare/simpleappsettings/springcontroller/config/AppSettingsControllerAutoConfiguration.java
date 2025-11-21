package com.mjukvare.simpleappsettings.springcontroller.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

/**
 * Auto-configuration for simple-appsettings REST controllers.
 * Automatically registers the AppsettingsController when this library is on the classpath.
 */
@AutoConfiguration
@EnableConfigurationProperties(ControllerProperties.class)
@ComponentScan(basePackages = "com.mjukvare.simpleappsettings.springcontroller.controllers")
public class AppSettingsControllerAutoConfiguration {
}
