package com.mjukvare.simpleappsettings.core;

import java.util.Objects;

public abstract class AppSetting {
    private String name;
    private String description;
    private boolean enabled;
    private Parameters parameters;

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

    /**
     * Get the parameters for this app setting.
     *
     * @return the parameters for this app setting.
     * @throws IllegalArgumentException if the parameters cannot be converted to the expected type.
     * @param <T> the expected type of the parameters.
     */
    public <T extends Parameters> T getParameters() {
        try {
            @SuppressWarnings("unchecked")
            T converted = (T) parameters;
            return converted;
        } catch (ClassCastException e) {
            throw new IllegalArgumentException("Parameters cannot be converted to the expected type", e);
        }
    }

    /**
     * Get the raw parameters for this app setting.
     */
    public Parameters getRawParameters() {
        return parameters;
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

