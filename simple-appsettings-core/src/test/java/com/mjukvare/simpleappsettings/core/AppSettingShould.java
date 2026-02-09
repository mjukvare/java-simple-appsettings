package com.mjukvare.simpleappsettings.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppSettingShould {

    @Test
    void deriveNameFromSettingTypeAnnotation() {
        // Arrange
        var setting = new TestAppSetting("test", 42);

        // Act
        String result = setting.getName();

        // Assert
        assertThat(result).isEqualTo("test");
    }

    @Test
    void fallbackToClassNameWhenNoAnnotation() {
        // Arrange
        var setting = new UnannotatedSetting("value");

        // Act
        String result = setting.getName();

        // Assert
        assertThat(result).isEqualTo("UnannotatedSetting");
    }

    @Test
    void provideEmptyDescriptionByDefault() {
        // Arrange
        var setting = new UnannotatedSetting("value");

        // Act
        String result = setting.getDescription();

        // Assert
        assertThat(result).isEmpty();
    }

    @Test
    void allowOverridingDescription() {
        // Arrange
        var setting = new TestAppSetting("test", 42);

        // Act
        String result = setting.getDescription();

        // Assert
        assertThat(result).isEqualTo("Test app setting for unit tests");
    }

    @Test
    void directlyAccessRecordFields() {
        // Arrange
        var setting = new TestAppSetting("myName", 123);

        // Act & Assert
        assertThat(setting.name()).isEqualTo("myName");
        assertThat(setting.value()).isEqualTo(123);
    }
}

record UnannotatedSetting(String data) implements AppSetting {}