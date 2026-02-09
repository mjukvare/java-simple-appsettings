package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.FeatureFlag;

/**
 * Context for feature flag disabled events.
 *
 * @param featureFlag the feature flag that was disabled
 */
public record OnFeatureDisabledContext(FeatureFlag featureFlag) {
}