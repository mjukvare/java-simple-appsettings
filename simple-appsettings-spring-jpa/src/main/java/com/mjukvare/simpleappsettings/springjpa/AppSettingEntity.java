package com.mjukvare.simpleappsettings.springjpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnTransformer;

import static com.mjukvare.simpleappsettings.springjpa.Constants.DEFAULT_TABLE_NAME;

/**
 * JPA entity for storing app settings.
 * Stores the setting name (from @SettingType annotation) and the setting's data as JSON.
 */
@Entity
@Table(name = DEFAULT_TABLE_NAME)
public class AppSettingEntity {

    @Id
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "data", nullable = false, columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::json")
    private String data;

    protected AppSettingEntity() {
        // JPA requires a no-arg constructor
    }

    public AppSettingEntity(String name, String data) {
        this.name = name;
        this.data = data;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}