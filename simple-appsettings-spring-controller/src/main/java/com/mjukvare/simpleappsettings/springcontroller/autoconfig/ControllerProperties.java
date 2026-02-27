package com.mjukvare.simpleappsettings.springcontroller.autoconfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuration properties for the Simple AppSettings controller.
 * Allows customization of the controller's base path.
 * @param basePath Base path for the appsettings controller endpoints. The value must start with a forward slash.
 *                 Defaults to "/api/appsettings".
 */
@ConfigurationProperties(prefix = "simple-appsettings.controller")
public record ControllerProperties(
        @DefaultValue("/api/appsettings")
        String basePath
) {
    private static final Logger log = LoggerFactory.getLogger(ControllerProperties.class);

    public ControllerProperties {
        if (basePath == null || basePath.isEmpty() || basePath.equals("/")) {
            log.warn("AppsettingsController base path is set to '{}'. " +
                    "This will make endpoints accessible at the root path. " +
                    "Is this intentional? Please revisit the application properties 'simple-appsettings.controller.base-path'", basePath);
        }
    }
}
