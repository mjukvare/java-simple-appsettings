package com.mjukvare.simpleappsettings.springjpa.autoconfig;

import com.mjukvare.simpleappsettings.springjpa.Constants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import static com.mjukvare.simpleappsettings.springjpa.Constants.DEFAULT_TABLE_NAME;

/**
 * Configuration properties for simple-appsettings JPA integration.
 * @param tableName The name of the database table used to store application settings defaults
 *                  to {@link Constants#DEFAULT_TABLE_NAME}
 */
@ConfigurationProperties(prefix = "simple-appsettings.jpa")
public record AppSettingsProperties(
        @DefaultValue(DEFAULT_TABLE_NAME)
        String tableName
) {
}
