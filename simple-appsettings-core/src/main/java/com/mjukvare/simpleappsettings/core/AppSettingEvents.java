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
 * <p>Supports both global handlers (fire for all settings) and type-filtered handlers
 * (fire only for specific types or interfaces).</p>
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * AppSettingEvents events = new AppSettingEvents()
 *     // Global handler - fires for ALL settings
 *     .onCreated(ctx -> log.info("Created: {}", ctx.setting().getName()))
 *
 *     // Type-specific handler - only fires for DarkMode
 *     .onCreated(DarkMode.class, darkMode -> {
 *         log.info("Dark mode set to: {}", darkMode.enabled());
 *     })
 *
 *     // Interface-based handler - fires for ALL FeatureFlags
 *     .onUpdated(FeatureFlag.class, flag -> {
 *         metrics.recordToggle(flag.getName(), flag.enabled());
 *     });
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

    private final Map<Class<?>, List<Consumer<? extends AppSetting>>> typedOnCreated = new ConcurrentHashMap<>();
    private final Map<Class<?>, List<Consumer<? extends AppSetting>>> typedOnDeleted = new ConcurrentHashMap<>();
    private final Map<Class<?>, List<Consumer<? extends AppSetting>>> typedOnUpdated = new ConcurrentHashMap<>();
    private final Map<Class<?>, List<Consumer<? extends FeatureFlag>>> typedOnFeatureEnabled = new ConcurrentHashMap<>();
    private final Map<Class<?>, List<Consumer<? extends FeatureFlag>>> typedOnFeatureDisabled = new ConcurrentHashMap<>();

    /**
     * Register a global handler for setting creation events.
     * Fires for all settings.
     */
    public AppSettingEvents onCreated(Consumer<OnCreatedContext> handler) {
        if (handler != null) {
            globalOnCreated.add(handler);
        }
        return this;
    }

    /**
     * Register a type-filtered handler for setting creation events.
     * Only fires when the created setting is assignable to the specified type.
     *
     * @param type    the setting type to filter on (can be a class or interface)
     * @param handler receives the setting cast to the specified type
     */
    public <T extends AppSetting> AppSettingEvents onCreated(Class<T> type, Consumer<T> handler) {
        if (handler != null) {
            typedOnCreated.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
        }
        return this;
    }

    /**
     * Register a global handler for setting deletion events.
     * Fires for all settings.
     */
    public AppSettingEvents onDeleted(Consumer<OnDeletedContext> handler) {
        if (handler != null) {
            globalOnDeleted.add(handler);
        }
        return this;
    }

    /**
     * Register a type-filtered handler for setting deletion events.
     * Only fires when the deleted setting is assignable to the specified type.
     */
    public <T extends AppSetting> AppSettingEvents onDeleted(Class<T> type, Consumer<T> handler) {
        if (handler != null) {
            typedOnDeleted.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
        }
        return this;
    }

    /**
     * Register a global handler for setting update events.
     * Fires for all settings.
     */
    public AppSettingEvents onUpdated(Consumer<OnUpdatedContext> handler) {
        if (handler != null) {
            globalOnUpdated.add(handler);
        }
        return this;
    }

    /**
     * Register a type-filtered handler for setting update events.
     * Only fires when the updated setting is assignable to the specified type.
     */
    public <T extends AppSetting> AppSettingEvents onUpdated(Class<T> type, Consumer<T> handler) {
        if (handler != null) {
            typedOnUpdated.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
        }
        return this;
    }

    /**
     * Register a global handler for feature enabled events.
     * Fires for all feature flags when enabled.
     */
    public AppSettingEvents onFeatureEnabled(Consumer<OnFeatureEnabledContext> handler) {
        if (handler != null) {
            globalOnFeatureEnabled.add(handler);
        }
        return this;
    }

    /**
     * Register a type-filtered handler for feature enabled events.
     * Only fires when the enabled feature flag is assignable to the specified type.
     */
    public <T extends FeatureFlag> AppSettingEvents onFeatureEnabled(Class<T> type, Consumer<T> handler) {
        if (handler != null) {
            typedOnFeatureEnabled.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
        }
        return this;
    }

    /**
     * Register a global handler for feature disabled events.
     * Fires for all feature flags when disabled.
     */
    public AppSettingEvents onFeatureDisabled(Consumer<OnFeatureDisabledContext> handler) {
        if (handler != null) {
            globalOnFeatureDisabled.add(handler);
        }
        return this;
    }

    /**
     * Register a type-filtered handler for feature disabled events.
     * Only fires when the disabled feature flag is assignable to the specified type.
     */
    public <T extends FeatureFlag> AppSettingEvents onFeatureDisabled(Class<T> type, Consumer<T> handler) {
        if (handler != null) {
            typedOnFeatureDisabled.computeIfAbsent(type, k -> new ArrayList<>()).add(handler);
        }
        return this;
    }

    void invokeCreated(OnCreatedContext ctx) {
        globalOnCreated.forEach(h -> h.accept(ctx));
        invokeTypedHandlers(typedOnCreated, ctx.setting());
    }

    void invokeDeleted(OnDeletedContext ctx) {
        globalOnDeleted.forEach(h -> h.accept(ctx));
        invokeTypedHandlers(typedOnDeleted, ctx.setting());
    }

    void invokeUpdated(OnUpdatedContext ctx) {
        globalOnUpdated.forEach(h -> h.accept(ctx));
        invokeTypedHandlers(typedOnUpdated, ctx.setting());
    }

    void invokeFeatureEnabled(OnFeatureEnabledContext ctx) {
        globalOnFeatureEnabled.forEach(h -> h.accept(ctx));
        invokeTypedFeatureFlagHandlers(typedOnFeatureEnabled, ctx.featureFlag());
    }

    void invokeFeatureDisabled(OnFeatureDisabledContext ctx) {
        globalOnFeatureDisabled.forEach(h -> h.accept(ctx));
        invokeTypedFeatureFlagHandlers(typedOnFeatureDisabled, ctx.featureFlag());
    }

    @SuppressWarnings("unchecked")
    private void invokeTypedHandlers(Map<Class<?>, List<Consumer<? extends AppSetting>>> handlers, AppSetting setting) {
        handlers.forEach((type, consumers) -> {
            if (type.isInstance(setting)) {
                consumers.forEach(consumer -> ((Consumer<AppSetting>) consumer).accept(setting));
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void invokeTypedFeatureFlagHandlers(Map<Class<?>, List<Consumer<? extends FeatureFlag>>> handlers, FeatureFlag flag) {
        handlers.forEach((type, consumers) -> {
            if (type.isInstance(flag)) {
                consumers.forEach(consumer -> ((Consumer<FeatureFlag>) consumer).accept(flag));
            }
        });
    }

    public <T extends AppSetting> void invokeFeatureToggle(T setting) {
        if (setting == null) {
            return;
        }

        if (setting instanceof FeatureFlag f) {
            if (f.enabled()) {
                invokeFeatureEnabled(new OnFeatureEnabledContext(f));
            } else {
                invokeFeatureDisabled(new OnFeatureDisabledContext(f));
            }
        }
    }
}