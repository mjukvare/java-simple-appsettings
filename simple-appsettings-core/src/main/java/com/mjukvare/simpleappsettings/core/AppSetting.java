package com.mjukvare.simpleappsettings.core;

import java.util.Objects;

public class AppSetting<T extends Parameters> {
    private String name;
    private String description;
    private boolean enabled;
    private T parameters;

    protected AppSetting() {
        // An empty default constructor to make it easily
        // integrate with e.g., Spring JPA.
    }

    public AppSetting(T parameters, boolean enabled, String description) {
        name = parameters.getClass().getSimpleName();
        this.parameters = parameters;
        this.enabled = enabled;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getDescription() {
        return description;
    }

    public T getParameters() {
        return parameters;
    }

    void setEnabled(boolean isEnabled) {
        this.enabled = isEnabled;
    }

    void setDescription(String description) {
        this.description = description;
    }

    void setParameters(T parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters cannot be null");
    }

}

