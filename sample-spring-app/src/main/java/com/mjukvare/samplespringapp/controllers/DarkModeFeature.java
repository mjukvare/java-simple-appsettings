package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.simpleappsettings.core.FeatureFlag;
import com.mjukvare.simpleappsettings.core.SettingType;

@SettingType("dark-mode")
public record DarkModeFeature(boolean enabled) implements FeatureFlag {
    @Override
    public String getDescription() {
        return "Enable dark mode UI theme";
    }
}
