package com.mjukvare.simpleappsettings.core;

/**
 * Lightweight representation of an app setting for listing purposes.
 * Contains only the name and description, without requiring full deserialization.
 *
 * @param name        the unique identifier of the setting
 * @param description a human-readable description
 */
public record AppSettingInfo(String name, String description) {
}