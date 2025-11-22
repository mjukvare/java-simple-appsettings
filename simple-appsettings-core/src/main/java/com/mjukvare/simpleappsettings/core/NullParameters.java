package com.mjukvare.simpleappsettings.core;

/**
 * Special "null" class to indicate an app setting with no parameters.
 */
public record NullParameters() implements Parameters {

    /**
     * Get NullParameters instance. Useful for app settings with no parameters.
     * @return NullParameters instance.
     */
    public static NullParameters empty() {
        return new NullParameters();
    }
}
