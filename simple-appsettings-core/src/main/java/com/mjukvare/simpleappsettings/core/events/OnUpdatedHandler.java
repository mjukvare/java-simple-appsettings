package com.mjukvare.simpleappsettings.core.events;

@FunctionalInterface
public interface OnUpdatedHandler {
    void handle(OnUpdatedContext ctx);
}