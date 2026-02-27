package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.AppSetting;

public record OnUpdatedContext(String name, AppSetting setting) {
}