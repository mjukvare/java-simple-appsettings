package com.mjukvare.simpleappsettings.springjpa.config;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

import static com.mjukvare.simpleappsettings.springjpa.config.AppSettingsProperties.DEFAULT_TABLE_NAME;

/**
 * Custom Hibernate naming strategy that allows configuring the app settings table name
 * via application properties while using Spring Boot's default naming for all other tables.
 */
public class AppSettingsPhysicalNamingStrategy implements PhysicalNamingStrategy {

    private final String appSettingsTableName;
    private final PhysicalNamingStrategy delegate;

    public AppSettingsPhysicalNamingStrategy(String appSettingsTableName, PhysicalNamingStrategy delegate) {
        this.appSettingsTableName = appSettingsTableName;
        this.delegate = delegate;
    }

    @Override
    public Identifier toPhysicalCatalogName(Identifier name, JdbcEnvironment context) {
        return delegate.toPhysicalCatalogName(name, context);
    }

    @Override
    public Identifier toPhysicalSchemaName(Identifier name, JdbcEnvironment context) {
        return delegate.toPhysicalSchemaName(name, context);
    }

    @Override
    public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment context) {
        // Only override the table name for AppSettingEntity
        if (name != null && DEFAULT_TABLE_NAME.equals(name.getText())) {
            return Identifier.toIdentifier(appSettingsTableName);
        }
        return delegate.toPhysicalTableName(name, context);
    }

    @Override
    public Identifier toPhysicalSequenceName(Identifier name, JdbcEnvironment context) {
        return delegate.toPhysicalSequenceName(name, context);
    }

    @Override
    public Identifier toPhysicalColumnName(Identifier name, JdbcEnvironment context) {
        return delegate.toPhysicalColumnName(name, context);
    }
}
