package com.mjukvare.simpleappsettings.core.events;

@FunctionalInterface
public interface OnDeletedHandler {
    void handle(OnDeletedContext ctx);
}