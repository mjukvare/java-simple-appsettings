package com.mjukvare.simpleappsettings.core.events;

import com.mjukvare.simpleappsettings.core.FeatureFlag;

/**
 * Context for feature flag enabled events.
 *
 * @param featureFlag the feature flag that was enabled
 */
public record OnFeatureEnabledContext(FeatureFlag featureFlag) {
}