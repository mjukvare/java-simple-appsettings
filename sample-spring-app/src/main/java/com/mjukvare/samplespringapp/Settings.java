package com.mjukvare.samplespringapp;

import com.mjukvare.simpleappsettings.core.FeatureFlag;
import com.mjukvare.simpleappsettings.core.SettingType;
import com.mjukvare.samplespringapp.settings.FileIdSetting;

public enum Settings {
    @SettingType(FeatureFlag.class)
    DARK_MODE,

    @SettingType(FeatureFlag.class)
    SOME_FEATURE,

    @SettingType(FileIdSetting.class)
    FILE_ID,

    MISSING_SETTING_TYPE
}