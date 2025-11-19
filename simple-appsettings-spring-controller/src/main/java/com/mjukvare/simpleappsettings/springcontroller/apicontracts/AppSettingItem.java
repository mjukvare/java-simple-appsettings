package com.mjukvare.simpleappsettings.springcontroller.apicontracts;

public record AppSettingItem(String name, String description, boolean enabled, Object parameters) {
}
