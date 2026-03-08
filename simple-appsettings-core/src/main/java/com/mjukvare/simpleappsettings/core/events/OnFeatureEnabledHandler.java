package com.mjukvare.simpleappsettings.core.events;

@FunctionalInterface
public interface OnFeatureEnabledHandler {
    void handle(OnFeatureEnabledContext ctx);
}