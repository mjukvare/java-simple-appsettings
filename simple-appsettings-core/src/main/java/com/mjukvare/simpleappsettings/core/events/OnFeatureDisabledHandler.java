package com.mjukvare.simpleappsettings.core.events;

@FunctionalInterface
public interface OnFeatureDisabledHandler {
    void handle(OnFeatureDisabledContext ctx);
}