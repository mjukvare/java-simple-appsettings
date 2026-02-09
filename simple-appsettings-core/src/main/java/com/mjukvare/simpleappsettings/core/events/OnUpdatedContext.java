package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.AppSetting;

/**
 * Context for setting updated events.
 *
 * @param setting the setting that was updated
 */
public record OnUpdatedContext(AppSetting setting) {
}