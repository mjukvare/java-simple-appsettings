package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

class AppSettingEventsShould {

    record RateLimit(int maxRequests) implements AppSetting {}

    enum TestSettings {
        @SettingType(FeatureFlag.class)
        DARK_MODE,

        @SettingType(FeatureFlag.class)
        NEW_CHECKOUT,

        @SettingType(RateLimit.class)
        RATE_LIMIT;
    }

    @Test
    void invokeGlobalOnCreatedHandler() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> captured.add(ctx.setting()));

        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        assertThat(captured).hasSize(1);
        assertThat(captured.get(0)).isInstanceOf(RateLimit.class);
    }

    @Test
    void invokeGlobalOnUpdatedHandler() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onUpdated(ctx -> captured.add(ctx.setting()));

        sut.invokeUpdated(new OnUpdatedContext("RATE_LIMIT", new RateLimit(200)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void invokeGlobalOnDeletedHandler() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onDeleted(ctx -> captured.add(ctx.setting()));

        sut.invokeDeleted(new OnDeletedContext("RATE_LIMIT", new RateLimit(100)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void invokeGlobalOnFeatureEnabledHandler() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(ctx -> captured.add(ctx.featureFlag()));

        sut.invokeFeatureEnabled(new OnFeatureEnabledContext("DARK_MODE", new FeatureFlag(true)));

        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).enabled()).isTrue();
    }

    @Test
    void invokeGlobalOnFeatureDisabledHandler() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled(ctx -> captured.add(ctx.featureFlag()));

        sut.invokeFeatureDisabled(new OnFeatureDisabledContext("DARK_MODE", new FeatureFlag(false)));

        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).enabled()).isFalse();
    }

    @Test
    void invokeNamedOnCreatedHandlerForMatchingName() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated("RATE_LIMIT", captured::add);

        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeNamedOnCreatedHandlerForNonMatchingName() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated("RATE_LIMIT", captured::add);

        sut.invokeCreated(new OnCreatedContext("DARK_MODE", new FeatureFlag(true)));

        assertThat(captured).isEmpty();
    }

    @Test
    void invokeEnumNamedOnCreatedHandler() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(TestSettings.RATE_LIMIT, captured::add);

        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void invokeNamedOnUpdatedHandlerForMatchingName() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onUpdated("RATE_LIMIT", captured::add);

        sut.invokeUpdated(new OnUpdatedContext("RATE_LIMIT", new RateLimit(200)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeNamedOnUpdatedHandlerForNonMatchingName() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onUpdated("RATE_LIMIT", captured::add);

        sut.invokeUpdated(new OnUpdatedContext("DARK_MODE", new FeatureFlag(true)));

        assertThat(captured).isEmpty();
    }

    @Test
    void invokeNamedOnDeletedHandlerForMatchingName() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onDeleted("RATE_LIMIT", captured::add);

        sut.invokeDeleted(new OnDeletedContext("RATE_LIMIT", new RateLimit(100)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeNamedOnDeletedHandlerForNonMatchingName() {
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onDeleted("RATE_LIMIT", captured::add);

        sut.invokeDeleted(new OnDeletedContext("DARK_MODE", new FeatureFlag(true)));

        assertThat(captured).isEmpty();
    }

    @Test
    void invokeNamedOnFeatureEnabledHandlerForMatchingName() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled("DARK_MODE", captured::add);

        sut.invokeFeatureEnabled(new OnFeatureEnabledContext("DARK_MODE", new FeatureFlag(true)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeNamedOnFeatureEnabledHandlerForNonMatchingName() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled("DARK_MODE", captured::add);

        sut.invokeFeatureEnabled(new OnFeatureEnabledContext("NEW_CHECKOUT", new FeatureFlag(true)));

        assertThat(captured).isEmpty();
    }

    @Test
    void invokeNamedOnFeatureDisabledHandlerForMatchingName() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled("DARK_MODE", captured::add);

        sut.invokeFeatureDisabled(new OnFeatureDisabledContext("DARK_MODE", new FeatureFlag(false)));

        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeNamedOnFeatureDisabledHandlerForNonMatchingName() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled("DARK_MODE", captured::add);

        sut.invokeFeatureDisabled(new OnFeatureDisabledContext("NEW_CHECKOUT", new FeatureFlag(false)));

        assertThat(captured).isEmpty();
    }

    @Test
    void invokeMultipleGlobalHandlers() {
        List<String> log = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> log.add("first"))
                .onCreated(ctx -> log.add("second"));

        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        assertThat(log).containsExactly("first", "second");
    }

    @Test
    void invokeBothGlobalAndNamedHandlers() {
        List<String> log = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> log.add("global"))
                .onCreated("RATE_LIMIT", s -> log.add("named"));

        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        assertThat(log).containsExactly("global", "named");
    }

    @Test
    void supportFluentChaining() {
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> {})
                .onCreated("RATE_LIMIT", s -> {})
                .onCreated(TestSettings.RATE_LIMIT, s -> {})
                .onUpdated(ctx -> {})
                .onUpdated("RATE_LIMIT", s -> {})
                .onDeleted(ctx -> {})
                .onDeleted("RATE_LIMIT", s -> {})
                .onFeatureEnabled(ctx -> {})
                .onFeatureEnabled("DARK_MODE", f -> {})
                .onFeatureDisabled(ctx -> {})
                .onFeatureDisabled("DARK_MODE", f -> {});

        assertThat(sut).isNotNull();
    }

    @Test
    void ignoreNullGlobalHandlers() {
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated((Consumer<OnCreatedContext>) null)
                .onDeleted((Consumer<OnDeletedContext>) null)
                .onUpdated((Consumer<OnUpdatedContext>) null)
                .onFeatureEnabled((Consumer<OnFeatureEnabledContext>) null)
                .onFeatureDisabled((Consumer<OnFeatureDisabledContext>) null);

        assertThat(sut).isNotNull();
    }

    @Test
    void invokeFeatureEnabledWhenToggleCalledWithEnabledFlag() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(ctx -> captured.add(ctx.featureFlag()));

        sut.invokeFeatureToggle("DARK_MODE", new FeatureFlag(true));

        assertThat(captured).hasSize(1);
    }

    @Test
    void invokeFeatureDisabledWhenToggleCalledWithDisabledFlag() {
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled(ctx -> captured.add(ctx.featureFlag()));

        sut.invokeFeatureToggle("DARK_MODE", new FeatureFlag(false));

        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeAnyHandlerWhenToggleCalledWithNonFeatureFlag() {
        List<String> log = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(ctx -> log.add("enabled"))
                .onFeatureDisabled(ctx -> log.add("disabled"));

        sut.invokeFeatureToggle("RATE_LIMIT", new RateLimit(100));

        assertThat(log).isEmpty();
    }
}