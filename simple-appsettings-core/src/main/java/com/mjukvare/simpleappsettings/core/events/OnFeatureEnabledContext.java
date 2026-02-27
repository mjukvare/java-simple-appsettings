package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.FeatureFlag;

public record OnFeatureEnabledContext(String name, FeatureFlag featureFlag) {
}