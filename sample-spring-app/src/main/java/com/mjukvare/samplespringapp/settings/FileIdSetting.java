package com.mjukvare.samplespringapp.settings;

import com.mjukvare.simpleappsettings.core.AppSetting;

public record FileIdSetting(String fileId, String path) implements AppSetting {
}