package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.testparameters.TestParameters;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class DefaultAppSettingManagerShould {

    @Test
    void storeNewAppSetting() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        var sut = new DefaultAppSettingManager(store);

        var parameters = new TestParameters("test");
        var appSetting = new TestAppSetting(parameters, true, "description");

        // Act
        sut.save(appSetting);

        // Assert
        verify(store, times(1)).save(appSetting);
    }

    @Test
    void removeAppSettingFromName() {
        SettingsStore store = mock(SettingsStore.class);
        var sut = new DefaultAppSettingManager(store);

        var parameters = new TestParameters("test");
        var appSetting = new TestAppSetting(parameters, true, "description");

        // Act
        sut.save(appSetting);

        // Assert
        assertThat(appSetting.getName()).isEqualTo("Test");
    }

    @Test
    void enableTheAppSetting() {
        // Arrange
        var parameters = new TestParameters("test");
        var appSetting = new TestAppSetting(parameters, true, "");
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(appSetting)).when(store).find("Test");

        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.enable(TestAppSetting.class);

        // Assert
        assertThat(appSetting.isEnabled()).isTrue();
    }

    @Test
    void checkIfAppSettingIsEnabled() {
        // Arrange
        var parameters = new TestParameters("test");
        var appSetting = new TestAppSetting(parameters, true, "");

        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(appSetting)).when(store).find("Test");
        var sut = new DefaultAppSettingManager(store);

        // Act
        boolean result = sut.isEnabled(TestAppSetting.class);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void updateParametersOfExistingAppSetting() {
        // Arrange
        var parameters = new TestParameters("test");
        var appSetting = new TestAppSetting(parameters, true, "");
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(appSetting)).when(store).find("Test");

        var sut = new DefaultAppSettingManager(store);
        TestParameters newParameters = new TestParameters("test2");

        // Act
        sut.updateParameters(TestAppSetting.class, newParameters);

        // Assert
        assertThat(((TestParameters)appSetting.getParameters()).name()).isEqualTo("test2");
    }

    @Test
    void deletesAppSettings() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        TestParameters parameters = new TestParameters("test");
        AbstractAppSetting appSetting = new TestAppSetting(parameters, true, "");
        doReturn(Optional.of(appSetting)).when(store).find("Test");

        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.delete(TestAppSetting.class);

        // Assert
        verify(store, times(1)).delete(appSetting);
    }
}

