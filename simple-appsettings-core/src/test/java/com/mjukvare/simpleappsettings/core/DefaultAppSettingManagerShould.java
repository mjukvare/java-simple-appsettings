package com.mjukvare.simpleappsettings.core;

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

        var setting = new TestAppSetting("test", 42);

        // Act
        sut.save(setting);

        // Assert
        verify(store, times(1)).save(setting);
    }

    @Test
    void useSettingTypeAnnotationForName() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        var sut = new DefaultAppSettingManager(store);

        var setting = new TestAppSetting("test", 42);

        // Act
        sut.save(setting);

        // Assert
        assertThat(setting.getName()).isEqualTo("test");
    }

    @Test
    void retrieveSettingByType() {
        // Arrange
        var setting = new TestAppSetting("test", 42);
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(setting)).when(store).find("test");

        var sut = new DefaultAppSettingManager(store);

        // Act
        TestAppSetting result = sut.get(TestAppSetting.class);

        // Assert
        assertThat(result).isEqualTo(setting);
        assertThat(result.name()).isEqualTo("test");
        assertThat(result.value()).isEqualTo(42);
    }

    @Test
    void findSettingByTypeReturnsOptional() {
        // Arrange
        var setting = new TestAppSetting("test", 42);
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(setting)).when(store).find("test");

        var sut = new DefaultAppSettingManager(store);

        // Act
        Optional<TestAppSetting> result = sut.find(TestAppSetting.class);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("test");
    }

    @Test
    void updateExistingAppSetting() {
        // Arrange
        var original = new TestAppSetting("original", 1);
        var updated = new TestAppSetting("updated", 2);
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(original)).when(store).find("test");

        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.update(updated);

        // Assert
        verify(store, times(1)).save(updated);
    }

    @Test
    void deletesAppSettings() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        var setting = new TestAppSetting("test", 42);
        doReturn(Optional.of(setting)).when(store).find("test");

        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.delete(TestAppSetting.class);

        // Assert
        verify(store, times(1)).delete(setting);
    }
}