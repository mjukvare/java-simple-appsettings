package com.mjukvare.simpleappsettings.core.events;

@FunctionalInterface
public interface OnCreatedHandler {
    void handle(OnCreatedContext ctx);
}