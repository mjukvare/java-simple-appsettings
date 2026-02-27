package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class DefaultAppSettingManagerShould {

    enum TestSettings {
        @SettingType(TestAppSetting.class)
        TEST_SETTING,

        @SettingType(FeatureFlag.class)
        DARK_MODE;
    }

    @Test
    void storeNewAppSetting() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        var sut = new DefaultAppSettingManager(store);
        var setting = new TestAppSetting(42);

        // Save
        sut.save(TestSettings.TEST_SETTING, setting);

        // Assert
        verify(store).save("TEST_SETTING", setting);
    }

    @Test
    void throwWhenSavingDuplicateSetting() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(true).when(store).exists("TEST_SETTING");
        var testSetting = new TestAppSetting(42);

        var sut = new DefaultAppSettingManager(store);

        // Act & Assert
        assertThatThrownBy(() -> sut.save(TestSettings.TEST_SETTING, testSetting))
                .isInstanceOf(AlreadyExistsException.class);
    }

    @Test
    void retrieveSettingByEnumKey() {
        // Arrange
        var setting = new TestAppSetting(42);
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(setting)).when(store).find("TEST_SETTING", TestAppSetting.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        TestAppSetting result = sut.get(TestSettings.TEST_SETTING);

        // Assert
        assertThat(result).isEqualTo(setting);
        assertThat(result.value()).isEqualTo(42);
    }

    @Test
    void findSettingByEnumKeyReturnsOptional() {
        // Arrange
        var setting = new TestAppSetting(42);
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(setting)).when(store).find("TEST_SETTING", TestAppSetting.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        Optional<TestAppSetting> result = sut.find(TestSettings.TEST_SETTING);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().value()).isEqualTo(42);
    }

    @Test
    void updateExistingAppSetting() {
        // Arrange
        var updated = new TestAppSetting(2);
        SettingsStore store = mock(SettingsStore.class);
        doReturn(true).when(store).exists("TEST_SETTING");
        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.update(TestSettings.TEST_SETTING, updated);

        // Assert
        verify(store).save("TEST_SETTING", updated);
    }

    @Test
    void throwWhenUpdatingNonExistentSetting() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(false).when(store).exists("TEST_SETTING");
        var testSetting = new TestAppSetting(1);
        var sut = new DefaultAppSettingManager(store);

        // Act & Assert
        assertThatThrownBy(() -> sut.update(TestSettings.TEST_SETTING, testSetting))
                .isInstanceOf(MissingAppSettingException.class);
    }

    @Test
    void deleteAppSetting() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        var setting = new TestAppSetting(42);
        doReturn(Optional.of(setting)).when(store).find("TEST_SETTING", TestAppSetting.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.delete(TestSettings.TEST_SETTING);

        // Assert
        verify(store).delete("TEST_SETTING");
    }

    @Test
    void toggleFeatureFlagByEnumKey() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(new FeatureFlag(false))).when(store).find("DARK_MODE", FeatureFlag.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.toggle(TestSettings.DARK_MODE, true);

        // Assert
        verify(store).save("DARK_MODE", new FeatureFlag(true));
    }

    @Test
    void toggleFeatureFlagByName() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(new FeatureFlag(true))).when(store).find("DARK_MODE", FeatureFlag.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        sut.toggle("DARK_MODE", false);

        // Assert
        verify(store).save("DARK_MODE", new FeatureFlag(false));
    }

    @Test
    void returnTrueWhenFeatureFlagIsEnabled() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(new FeatureFlag(true))).when(store).find("DARK_MODE", FeatureFlag.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        boolean result = sut.enabled(TestSettings.DARK_MODE);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    void returnFalseWhenFeatureFlagIsDisabled() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.of(new FeatureFlag(false))).when(store).find("DARK_MODE", FeatureFlag.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        boolean result = sut.enabled(TestSettings.DARK_MODE);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void returnFalseWhenFeatureFlagNotYetSaved() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(Optional.empty()).when(store).find("DARK_MODE", FeatureFlag.class);
        var sut = new DefaultAppSettingManager(store);

        // Act
        boolean result = sut.enabled(TestSettings.DARK_MODE);

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    void throwWhenTogglingNonFeatureFlagKey() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        var sut = new DefaultAppSettingManager(store);

        // Act & Assert
        assertThatThrownBy(() -> sut.toggle(TestSettings.TEST_SETTING, true))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void listAppSettings() {
        // Arrange
        SettingsStore store = mock(SettingsStore.class);
        doReturn(List.of(new AppSettingInfo("TEST_SETTING"))).when(store).listAll();
        var sut = new DefaultAppSettingManager(store);

        // Act
        List<AppSettingInfo> result = sut.list();

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("TEST_SETTING");
    }
}