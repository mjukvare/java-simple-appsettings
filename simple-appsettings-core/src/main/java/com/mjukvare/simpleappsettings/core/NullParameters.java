package com.mjukvare.simpleappsettings.core;

/**
 * Special "null" class to indicate an app setting with no parameters.
 */
public record NullParameters() implements Parameters {
    public static NullParameters empty() {
        return new NullParameters();
    }
}
