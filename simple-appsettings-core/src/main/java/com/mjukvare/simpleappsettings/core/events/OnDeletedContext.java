package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.AppSetting;

public record OnDeletedContext(String name, AppSetting setting) {
}