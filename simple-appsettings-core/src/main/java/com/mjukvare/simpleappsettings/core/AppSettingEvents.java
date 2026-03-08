package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Dispatcher for app setting lifecycle events.
 *
 * <p>Handlers are registered via {@code addHandler} and invoked according to their scope:
 *
 * <ul>
 *   <li>Handlers <em>without</em> {@link ForSetting} are global — invoked for every event of their type.</li>
 *   <li>Handlers <em>with</em> {@link ForSetting} are scoped — invoked only when the setting name matches.</li>
 * </ul>
 *
 * <pre>{@code
 * @Component
 * @ForSetting("DARK_MODE")
 * class DarkModeEnabledHandler implements OnFeatureEnabledHandler {
 *     @Override
 *     public void handle(OnFeatureEnabledContext ctx) {
 *         // react to DARK_MODE being enabled
 *     }
 * }
 * }</pre>
 *
 * <p>A handler without {@code @ForSetting} receives all events of its type:
 *
 * <pre>{@code
 * @Component
 * class AuditOnUpdatedHandler implements OnUpdatedHandler {
 *     @Override
 *     public void handle(OnUpdatedContext ctx) {
 *         audit.record(ctx.name(), ctx.setting());
 *     }
 * }
 * }</pre>
 */
public class AppSettingEvents {

    private final Logger log = LoggerFactory.getLogger(AppSettingEvents.class);

    private final List<OnCreatedHandler> onCreated = new ArrayList<>();
    private final List<OnUpdatedHandler> onUpdated = new ArrayList<>();
    private final List<OnDeletedHandler> onDeleted = new ArrayList<>();
    private final List<OnFeatureEnabledHandler> onFeatureEnabled = new ArrayList<>();
    private final List<OnFeatureDisabledHandler> onFeatureDisabled = new ArrayList<>();

    public AppSettingEvents addHandler(OnCreatedHandler handler) {
        onCreated.add(handler);
        return this;
    }

    public AppSettingEvents addHandler(OnUpdatedHandler handler) {
        onUpdated.add(handler);
        return this;
    }

    public AppSettingEvents addHandler(OnDeletedHandler handler) {
        onDeleted.add(handler);
        return this;
    }

    public AppSettingEvents addHandler(OnFeatureEnabledHandler handler) {
        onFeatureEnabled.add(handler);
        return this;
    }

    public AppSettingEvents addHandler(OnFeatureDisabledHandler handler) {
        onFeatureDisabled.add(handler);
        return this;
    }

    private <H> void dispatch(List<H> handlers, String name, Consumer<H> action) {
        log.trace("Dispatching event to {} handlers: {}", handlers.size(), name);
        for (H handler : handlers) {
            ForSetting scope = handler.getClass().getAnnotation(ForSetting.class);
            if (scope == null || scope.value().equals(name)) {
                log.trace("Handler {} has scope: {}", handler.getClass().getName(), scope);
                action.accept(handler);
            }
        }
    }

    void invokeCreated(OnCreatedContext ctx) {
        dispatch(onCreated, ctx.name(), h -> h.handle(ctx));
    }

    void invokeUpdated(OnUpdatedContext ctx) {
        dispatch(onUpdated, ctx.name(), h -> h.handle(ctx));
    }

    void invokeDeleted(OnDeletedContext ctx) {
        dispatch(onDeleted, ctx.name(), h -> h.handle(ctx));
    }

    void invokeFeatureEnabled(OnFeatureEnabledContext ctx) {
        dispatch(onFeatureEnabled, ctx.name(), h -> h.handle(ctx));
    }

    void invokeFeatureDisabled(OnFeatureDisabledContext ctx) {
        dispatch(onFeatureDisabled, ctx.name(), h -> h.handle(ctx));
    }

    void invokeFeatureToggle(String name, AppSetting setting) {
        if (!(setting instanceof FeatureFlag f)) {
            log.error("Cannot invoke feature toggle for non-feature flag setting: {}", name);
            return;
        }

        if (f.enabled()) {
            invokeFeatureEnabled(new OnFeatureEnabledContext(name, f));
        } else {
            invokeFeatureDisabled(new OnFeatureDisabledContext(name, f));
        }
    }
}