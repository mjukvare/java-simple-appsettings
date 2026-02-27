package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Event registry for app setting lifecycle events.
 *
 * <p>Supports global handlers (fire for all settings) and name-based handlers
 * (fire only for a specific setting). Names can be provided as enum constants
 * or strings.</p>
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * AppSettingEvents events = new AppSettingEvents()
 *     .onCreated(ctx -> log.info("Created: {}", ctx.name()))
 *     .onFeatureEnabled(Settings.DARK_MODE, flag -> applyTheme(flag.enabled()))
 *     .onUpdated(Settings.RATE_LIMIT, setting -> reconfigure((RateLimit) setting));
 *
 * manager.setEvents(events);
 * }</pre>
 */
public class AppSettingEvents {

    private final List<Consumer<OnCreatedContext>> globalOnCreated = new ArrayList<>();
    private final List<Consumer<OnDeletedContext>> globalOnDeleted = new ArrayList<>();
    private final List<Consumer<OnUpdatedContext>> globalOnUpdated = new ArrayList<>();
    private final List<Consumer<OnFeatureEnabledContext>> globalOnFeatureEnabled = new ArrayList<>();
    private final List<Consumer<OnFeatureDisabledContext>> globalOnFeatureDisabled = new ArrayList<>();

    private final Map<String, List<Consumer<AppSetting>>> namedOnCreated = new ConcurrentHashMap<>();
    private final Map<String, List<Consumer<AppSetting>>> namedOnDeleted = new ConcurrentHashMap<>();
    private final Map<String, List<Consumer<AppSetting>>> namedOnUpdated = new ConcurrentHashMap<>();
    private final Map<String, List<Consumer<FeatureFlag>>> namedOnFeatureEnabled = new ConcurrentHashMap<>();
    private final Map<String, List<Consumer<FeatureFlag>>> namedOnFeatureDisabled = new ConcurrentHashMap<>();


    public AppSettingEvents onCreated(Consumer<OnCreatedContext> handler) {
        if (handler != null) globalOnCreated.add(handler);
        return this;
    }

    public AppSettingEvents onDeleted(Consumer<OnDeletedContext> handler) {
        if (handler != null) globalOnDeleted.add(handler);
        return this;
    }

    public AppSettingEvents onUpdated(Consumer<OnUpdatedContext> handler) {
        if (handler != null) globalOnUpdated.add(handler);
        return this;
    }

    public AppSettingEvents onFeatureEnabled(Consumer<OnFeatureEnabledContext> handler) {
        if (handler != null) globalOnFeatureEnabled.add(handler);
        return this;
    }

    public AppSettingEvents onFeatureDisabled(Consumer<OnFeatureDisabledContext> handler) {
        if (handler != null) globalOnFeatureDisabled.add(handler);
        return this;
    }


    public AppSettingEvents onCreated(Enum<?> key, Consumer<AppSetting> handler) {
        return onCreated(key.name(), handler);
    }

    public AppSettingEvents onDeleted(Enum<?> key, Consumer<AppSetting> handler) {
        return onDeleted(key.name(), handler);
    }

    public AppSettingEvents onUpdated(Enum<?> key, Consumer<AppSetting> handler) {
        return onUpdated(key.name(), handler);
    }

    public AppSettingEvents onFeatureEnabled(Enum<?> key, Consumer<FeatureFlag> handler) {
        return onFeatureEnabled(key.name(), handler);
    }

    public AppSettingEvents onFeatureDisabled(Enum<?> key, Consumer<FeatureFlag> handler) {
        return onFeatureDisabled(key.name(), handler);
    }


    public AppSettingEvents onCreated(String name, Consumer<AppSetting> handler) {
        if (handler != null) namedOnCreated.computeIfAbsent(name, k -> new ArrayList<>()).add(handler);
        return this;
    }

    public AppSettingEvents onDeleted(String name, Consumer<AppSetting> handler) {
        if (handler != null) namedOnDeleted.computeIfAbsent(name, k -> new ArrayList<>()).add(handler);
        return this;
    }

    public AppSettingEvents onUpdated(String name, Consumer<AppSetting> handler) {
        if (handler != null) namedOnUpdated.computeIfAbsent(name, k -> new ArrayList<>()).add(handler);
        return this;
    }

    public AppSettingEvents onFeatureEnabled(String name, Consumer<FeatureFlag> handler) {
        if (handler != null) namedOnFeatureEnabled.computeIfAbsent(name, k -> new ArrayList<>()).add(handler);
        return this;
    }

    public AppSettingEvents onFeatureDisabled(String name, Consumer<FeatureFlag> handler) {
        if (handler != null) namedOnFeatureDisabled.computeIfAbsent(name, k -> new ArrayList<>()).add(handler);
        return this;
    }


    void invokeCreated(OnCreatedContext ctx) {
        globalOnCreated.forEach(h -> h.accept(ctx));
        namedOnCreated.getOrDefault(ctx.name(), List.of()).forEach(h -> h.accept(ctx.setting()));
    }

    void invokeDeleted(OnDeletedContext ctx) {
        globalOnDeleted.forEach(h -> h.accept(ctx));
        namedOnDeleted.getOrDefault(ctx.name(), List.of()).forEach(h -> h.accept(ctx.setting()));
    }

    void invokeUpdated(OnUpdatedContext ctx) {
        globalOnUpdated.forEach(h -> h.accept(ctx));
        namedOnUpdated.getOrDefault(ctx.name(), List.of()).forEach(h -> h.accept(ctx.setting()));
    }

    void invokeFeatureEnabled(OnFeatureEnabledContext ctx) {
        globalOnFeatureEnabled.forEach(h -> h.accept(ctx));
        namedOnFeatureEnabled.getOrDefault(ctx.name(), List.of()).forEach(h -> h.accept(ctx.featureFlag()));
    }

    void invokeFeatureDisabled(OnFeatureDisabledContext ctx) {
        globalOnFeatureDisabled.forEach(h -> h.accept(ctx));
        namedOnFeatureDisabled.getOrDefault(ctx.name(), List.of()).forEach(h -> h.accept(ctx.featureFlag()));
    }

    void invokeFeatureToggle(String name, AppSetting setting) {
        if (setting instanceof FeatureFlag f) {
            if (f.enabled()) {
                invokeFeatureEnabled(new OnFeatureEnabledContext(name, f));
            } else {
                invokeFeatureDisabled(new OnFeatureDisabledContext(name, f));
            }
        }
    }
}