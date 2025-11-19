package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.testparameters.TestParameters;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AppSettingsManagerShould {

    @Test
    void storeNewAppSetting() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        var sut = new AppSettingsManager(store);

        var parameters = new TestParameters("test");

        // Act
        AppSetting<TestParameters> result = sut.createNew(parameters, "description");

        // Assert
        assertThat(result.getParameters()).isSameAs(parameters);
        assertThat(result.isEnabled()).isTrue();
        assertThat(result.getDescription()).isEqualTo("description");
    }

    @Test
    void enableTheAppSetting() {
        // Arrange
        var parameters = new TestParameters("test");
        var appSetting = new AppSetting<>(parameters, true, "");
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(appSetting)).when(store).find(appSetting.getName());

        var sut = new AppSettingsManager(store);

        // Act
        sut.enable(parameters.getClass());

        // Assert
        assertThat(appSetting.isEnabled()).isTrue();
    }

    @Test
    void checkIfAppSettingIsEnabled() {
        // Arrange
        var parameters = new TestParameters("test");
        var appSetting = new AppSetting<>(parameters, true, "");

        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(appSetting)).when(store).find(appSetting.getName());
        var sut = new AppSettingsManager(store);

        // Act
        boolean result = sut.isEnabled(parameters.getClass());

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void updateParametersOfExistingAppSetting() {
        // Arrange
        var parameters = new TestParameters("test");
        var appSetting = new AppSetting<>(parameters, true, "");
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(appSetting)).when(store).find(appSetting.getName());

        var sut = new AppSettingsManager(store);
        TestParameters newParameters = new TestParameters("test2");

        // Act
        sut.updateParameters(newParameters);

        // Assert
        assertThat(appSetting.getParameters().name()).isEqualTo("test2");
    }

    @Test
    void deletesAppSettings() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        TestParameters parameters = new TestParameters("test");
        AppSetting<TestParameters> appSetting = new AppSetting<>(parameters, true, "");
        doReturn(Optional.of(appSetting)).when(store).find(appSetting.getName());

        var sut = new AppSettingsManager(store);

        // Act
        sut.delete(parameters.getClass());

        // Assert
        verify(store, times(1)).delete(appSetting);
    }
}
