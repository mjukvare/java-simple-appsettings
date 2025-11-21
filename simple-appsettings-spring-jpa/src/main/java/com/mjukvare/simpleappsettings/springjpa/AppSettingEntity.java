package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.Parameters;
import jakarta.persistence.*;
import org.hibernate.annotations.ColumnTransformer;

import static com.mjukvare.simpleappsettings.springjpa.config.AppSettingsProperties.DEFAULT_TABLE_NAME;

/**
 * JPA entity for storing app settings.
 */
@Entity
@Table(name = DEFAULT_TABLE_NAME)
public class AppSettingEntity {

    @Id
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "parameters", nullable = false, columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::json")
    @Convert(converter = ParametersConverter.class)
    private Parameters parameters;

    protected AppSettingEntity() {
        // JPA requires a no-arg constructor
    }

    public AppSettingEntity(String name, String description, boolean enabled, String type, Parameters parameters) {
        this.name = name;
        this.description = description;
        this.enabled = enabled;
        this.type = type;
        this.parameters = parameters;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Parameters getParameters() {
        return parameters;
    }

    public void setParameters(Parameters parameters) {
        this.parameters = parameters;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
