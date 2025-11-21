package com.mjukvare.simpleappsettings.springcontroller.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for the Simple AppSettings controller.
 * Allows customization of the controller's base path.
 */
@ConfigurationProperties(prefix = "simple-appsettings.controller")
public class ControllerProperties {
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
        this.basePath = basePath;
    }
}
