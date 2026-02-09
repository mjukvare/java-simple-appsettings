package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.SettingType;

@SettingType("file-id")
public record FileIdSetting(String fileId, String path) implements AppSetting {
    @Override
    public String getDescription() {
        return "File ID configuration";
    }
}
