package com.mjukvare.simpleappsettings.core;

import java.util.Objects;

public abstract class AppSetting {
    private String name;
    private String description;
    private boolean enabled;
    private Parameters parameters;

    private AppSetting() {
        // An empty default constructor to make it easily
        // integrate with e.g., Spring JPA.
    }

    protected AppSetting(Parameters parameters, boolean enabled, String description) {
        name = this.getClass().getSimpleName();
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

    public <T extends Parameters> T getParameters() {
        try {
            @SuppressWarnings("unchecked")
            T converted = (T) parameters;
            return converted;
        } catch (ClassCastException e) {
            throw new IllegalArgumentException("Parameters cannot be converted to the expected type", e);
        }
    }

    void setName(String name) {
        this.name = name;
    }

    void setEnabled(boolean isEnabled) {
        this.enabled = isEnabled;
    }

    void setDescription(String description) {
        this.description = description;
    }

    <T extends Parameters> void setParameters(T parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters cannot be null");
    }

}

