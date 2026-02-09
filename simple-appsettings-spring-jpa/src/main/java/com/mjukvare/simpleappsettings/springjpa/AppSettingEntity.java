package com.mjukvare.simpleappsettings.springjpa;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnTransformer;

import static com.mjukvare.simpleappsettings.springjpa.config.AppSettingsProperties.DEFAULT_TABLE_NAME;

/**
 * JPA entity for storing app settings.
 * Stores the setting name (from @SettingType annotation), the fully qualified class name for deserialization,
 * and the setting's data as JSON.
 */
@Entity
@Table(name = DEFAULT_TABLE_NAME)
public class AppSettingEntity {

    @Id
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "data", nullable = false, columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::json")
    private String data;

    protected AppSettingEntity() {
        // JPA requires a no-arg constructor
    }

    public AppSettingEntity(String name, String type, String data) {
        this.name = name;
        this.type = type;
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}