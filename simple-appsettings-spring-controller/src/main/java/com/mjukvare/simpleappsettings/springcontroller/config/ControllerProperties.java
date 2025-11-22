package com.mjukvare.simpleappsettings.springcontroller.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the Simple AppSettings controller.
 * Allows customization of the controller's base path.
 */
@ConfigurationProperties(prefix = "simple-appsettings.controller")
public class ControllerProperties {
    private static final Logger log = LoggerFactory.getLogger(ControllerProperties.class);

    /**
     * Base path for the appsettings controller endpoints. The value must start with a forward slash.
     * Defaults to "/api/appsettings".
     */
    @SuppressWarnings("java:S1075")
    private String basePath = "/api/appsettings";

    public String getBasePath() {
        return basePath;
    }

    public void setBasePath(String basePath) {
        if (basePath == null || basePath.isEmpty() || basePath.equals("/")) {
            log.warn("AppsettingsController base path is set to '{}'. " +
                    "This will make endpoints accessible at the root path. " +
                    "Is this intentional? Please revisit the application properties 'simple-appsettings.controller.base-path'", basePath);
        }
        this.basePath = basePath;
    }
}
