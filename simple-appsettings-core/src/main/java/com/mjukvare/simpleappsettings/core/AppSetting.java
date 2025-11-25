package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.exceptions.NoParametersException;

public sealed interface AppSetting permits AbstractAppSetting {
    /**
     * @return the name of this app setting.
     */
    String getName();

    /**
     * Set the name of this app setting.
     * @param name the new name of this app setting.
     */
    void setName(String name);

    /**
     * @return a description for this app setting.
     */
    String getDescription();

    /**
     * @return true if this app setting is enabled, false otherwise.
     */
    boolean isEnabled();

    /**
     * Enable this app setting.
     */
    void enable();

    /**
     * Disable this app setting.
     */
    void disable();

    /**
     * Get the parameters for this app setting in the requested type.
     *
     * @return the parameters for this app setting.
     * @param <T> the type of parameters.
     * @throws NoParametersException may throw this exception if the app setting does not have parameters.
     */
    <T extends Parameters> T getParameters();

    /**
     * Set the parameters for this app setting.
     * @param parameters the new parameters.
     * @param <T> the type of parameters.
     */
    <T extends Parameters> void setParameters(T parameters);

    /**
     * Get the raw parameters for this app setting.
     * @return the raw parameters for this app setting.
     */
    Object getRawParameters();
}
