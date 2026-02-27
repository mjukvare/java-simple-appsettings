package com.mjukvare.simpleappsettings.springenumvalidation;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.FeatureFlag;
import com.mjukvare.simpleappsettings.core.SettingType;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class AppSettingsEnumValidatorShould {

    record SomeSetting(String value) implements AppSetting {}

    enum FullyAnnotatedSettings {
        @SettingType(FeatureFlag.class)
        DARK_MODE,

        @SettingType(SomeSetting.class)
        FILE_ID
    }

    enum PartiallyAnnotatedSettings {
        @SettingType(FeatureFlag.class)
        DARK_MODE,

        FILE_ID  // missing @SettingType
    }

    @Test
    void checkExistenceForEachAnnotatedConstant() {
        SettingsStore store = mock(SettingsStore.class);
        when(store.exists(anyString())).thenReturn(true);
        var sut = new AppSettingsEnumValidator(store, List.of(AppSettingsEnum.of(FullyAnnotatedSettings.class)));

        sut.afterSingletonsInstantiated();

        verify(store).exists("DARK_MODE");
        verify(store).exists("FILE_ID");
    }

    @Test
    void skipExistenceCheckForConstantsWithoutSettingType() {
        SettingsStore store = mock(SettingsStore.class);
        when(store.exists(anyString())).thenReturn(true);
        var sut = new AppSettingsEnumValidator(store, List.of(AppSettingsEnum.of(PartiallyAnnotatedSettings.class)));

        sut.afterSingletonsInstantiated();

        verify(store).exists("DARK_MODE");
        verify(store, never()).exists("FILE_ID");
    }

    @Test
    void checkAllEnumsWhenMultipleRegistered() {
        SettingsStore store = mock(SettingsStore.class);
        when(store.exists(anyString())).thenReturn(true);
        var sut = new AppSettingsEnumValidator(store, List.of(
                AppSettingsEnum.of(FullyAnnotatedSettings.class),
                AppSettingsEnum.of(PartiallyAnnotatedSettings.class)
        ));

        sut.afterSingletonsInstantiated();

        // FullyAnnotatedSettings: DARK_MODE + FILE_ID
        // PartiallyAnnotatedSettings: DARK_MODE (FILE_ID skipped - no annotation)
        verify(store, times(2)).exists("DARK_MODE");
        verify(store, times(1)).exists("FILE_ID");
    }

    @Test
    void completeWithoutExceptionWhenStoreIsEmpty() {
        SettingsStore store = mock(SettingsStore.class);
        when(store.exists(anyString())).thenReturn(false);
        var sut = new AppSettingsEnumValidator(store, List.of(AppSettingsEnum.of(FullyAnnotatedSettings.class)));

        // Should not throw - missing settings only produce warnings
        sut.afterSingletonsInstantiated();

        verify(store).exists("DARK_MODE");
        verify(store).exists("FILE_ID");
    }
}