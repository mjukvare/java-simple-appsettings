package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.AppSetting;

public record OnCreatedContext(String name, AppSetting setting) {
}