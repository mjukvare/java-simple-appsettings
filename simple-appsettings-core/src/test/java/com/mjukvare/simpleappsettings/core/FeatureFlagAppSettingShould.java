package com.mjukvare.simpleappsettings.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class FeatureFlagAppSettingShould {

    @Test
    void demo() {
        // Arrange
        var sut = new FeatureFlagAppSetting();
        FeatureFlagParameters parameters = new FeatureFlagParameters(false);
        sut.setParameters(parameters);

        // Act
        boolean result = sut.getParameters().enabled();

        // Assert
        assertThat(result).isFalse();
    }
}