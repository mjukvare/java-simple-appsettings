package com.mjukvare.simpleappsettings.springjpa.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for simple-appsettings JPA integration.
 */
@ConfigurationProperties(prefix = "simple-appsettings.jpa")
public class AppSettingsProperties {

    public static final String DEFAULT_TABLE_NAME = "appsettings";

    /**
     * The name of the database table used to store application settings.
     * Defaults to 'appsettings'.
     */
    private String tableName = DEFAULT_TABLE_NAME;

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }
}
