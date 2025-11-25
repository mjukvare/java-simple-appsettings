package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.testparameters.TestParameters;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AbstractAppSettingsShould {

    @Test
    void beNamedAfterTheClass() {
        // Arrange
        TestParameters parameters = new TestParameters("test");
        var settings = new TestAppSetting(parameters, true, "test");

        // Act
        String result = settings.getName();

        // Assert
        assertThat(result).isEqualTo(TestAppSetting.class.getSimpleName());
    }

    @Test
    void returnTheParameters() {
        // Arrange
        TestParameters parameters = new TestParameters("test");
        var settings = new TestAppSetting(parameters, true, "test");

        // Act
        TestParameters result = settings.getParameters();

        // Assert
        assertThat(result.name()).isEqualTo("test");
    }

    @Test
    void returnTheRawParameters() {
        // Arrange
        TestParameters parameters = new TestParameters("test");
        var settings = new TestAppSetting(parameters, true, "test");

        // Act
        Parameters result = settings.getRawParameters();

        // Assert
        assertThat(result).isInstanceOf(TestParameters.class);
    }

}
