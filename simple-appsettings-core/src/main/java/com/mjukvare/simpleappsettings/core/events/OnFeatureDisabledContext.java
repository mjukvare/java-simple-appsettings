package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.FeatureFlag;

public record OnFeatureDisabledContext(String name, FeatureFlag featureFlag) {
}