package com.mjukvare.simpleappsettings.core.events;

import java.util.function.Consumer;

public class AppSettingEvents {
    private Consumer<OnCreatedContext> onCreated = ctx -> {};
    private Consumer<OnDeletedContext> onDeleted = ctx -> {};
    private Consumer<OnParametersUpdatedContext> onParametersUpdated = ctx -> {};
    private Consumer<OnEnabledContext> onEnabled = ctx -> {};
    private Consumer<OnDisabledContext> onDisabled = ctx -> {};

    public AppSettingEvents onCreated(Consumer<OnCreatedContext> handler) {
        this.onCreated = handler != null ? handler : ctx -> {};
        return this;
    }

    public AppSettingEvents onDeleted(Consumer<OnDeletedContext> handler) {
        this.onDeleted = handler != null ? handler : ctx -> {};
        return this;
    }

    public AppSettingEvents onParametersUpdated(Consumer<OnParametersUpdatedContext> handler) {
        this.onParametersUpdated = handler != null ? handler : ctx -> {};
        return this;
    }

    public AppSettingEvents onEnabled(Consumer<OnEnabledContext> handler) {
        this.onEnabled = handler != null ? handler : ctx -> {};
        return this;
    }

    public AppSettingEvents onDisabled(Consumer<OnDisabledContext> handler) {
        this.onDisabled = handler != null ? handler : ctx -> {};
        return this;
    }

    public void invokeCreated(OnCreatedContext ctx) {
        onCreated.accept(ctx);
    }

    public void invokeDeleted(OnDeletedContext ctx) {
        onDeleted.accept(ctx);
    }

    public void invokeParametersUpdated(OnParametersUpdatedContext ctx) {
        onParametersUpdated.accept(ctx);
    }

    public void invokeEnabled(OnEnabledContext ctx) {
        onEnabled.accept(ctx);
    }

    public void invokeDisabled(OnDisabledContext ctx) {
        onDisabled.accept(ctx);
    }
}
