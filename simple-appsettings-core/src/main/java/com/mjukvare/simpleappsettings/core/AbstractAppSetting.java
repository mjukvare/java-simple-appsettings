package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.exceptions.NoParametersException;

import java.util.Objects;

/**
 * Base class for app settings.
 */
public abstract non-sealed class AbstractAppSetting<T extends Parameters> implements AppSetting {
    private String name;
    private String description;
    private boolean enabled;
    private Parameters parameters;

    protected AbstractAppSetting() {
        this.name = this.getClass().getSimpleName();
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * @return whether this app setting is enabled.
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * @return a description for this app setting.
     */
    public String getDescription() {
        return description;
    }

    @Override
    public void enable() {
        this.enabled = true;
    }

    @Override
    public void disable() {
        this.enabled = false;
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException if the parameters cannot be converted to the expected type.
     */
    @Override
    @SuppressWarnings("unchecked")
    public T getParameters() {
        if (parameters == null) throw new NoParametersException(this);

        try {
            return (T) parameters;
        } catch (ClassCastException e) {
            throw new IllegalArgumentException("Parameters cannot be converted to the expected type", e);
        }
    }

    /**
     * Get the raw parameters for this app setting. If no parameters are set, returns an empty NullParameters instance.
     * @return the raw parameters for this app setting.
     */
    @Override
    public Parameters getRawParameters() {
        if (parameters == null) return NullParameters.empty();
        return parameters;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    protected void setDescription(String description) {
        this.description = description;
    }

    protected void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public void setParameters(Parameters parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters cannot be null");
    }

}

