package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AppSettingEventsShould {

    @SettingType("dark-mode")
    record DarkMode(boolean enabled) implements FeatureFlag {}

    @SettingType("new-checkout")
    record NewCheckout(boolean enabled) implements FeatureFlag {}

    @SettingType("rate-limit")
    record RateLimit(int maxRequests) implements AppSetting {}

    @Test
    void invokeGlobalOnCreatedHandler() {
        // Arrange
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> captured.add(ctx.setting()));

        // Act
        sut.invokeCreated(new OnCreatedContext(new RateLimit(100)));

        // Assert
        assertThat(captured).hasSize(1);
        assertThat(captured.get(0)).isInstanceOf(RateLimit.class);
    }

    @Test
    void invokeGlobalOnUpdatedHandler() {
        // Arrange
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onUpdated(ctx -> captured.add(ctx.setting()));

        // Act
        sut.invokeUpdated(new OnUpdatedContext(new RateLimit(200)));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void invokeGlobalOnDeletedHandler() {
        // Arrange
        List<AppSetting> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onDeleted(ctx -> captured.add(ctx.setting()));

        // Act
        sut.invokeDeleted(new OnDeletedContext(new RateLimit(100)));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void invokeGlobalOnFeatureEnabledHandler() {
        // Arrange
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(ctx -> captured.add(ctx.featureFlag()));

        // Act
        sut.invokeFeatureEnabled(new OnFeatureEnabledContext(new DarkMode(true)));

        // Assert
        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).enabled()).isTrue();
    }

    @Test
    void invokeGlobalOnFeatureDisabledHandler() {
        // Arrange
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled(ctx -> captured.add(ctx.featureFlag()));

        // Act
        sut.invokeFeatureDisabled(new OnFeatureDisabledContext(new DarkMode(false)));

        // Assert
        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).enabled()).isFalse();
    }

    @Test
    void invokeTypedOnCreatedHandlerForMatchingType() {
        // Arrange
        List<RateLimit> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(RateLimit.class, captured::add);

        // Act
        sut.invokeCreated(new OnCreatedContext(new RateLimit(100)));

        // Assert
        assertThat(captured).hasSize(1);
        assertThat(captured.get(0).maxRequests()).isEqualTo(100);
    }

    @Test
    void notInvokeTypedOnCreatedHandlerForNonMatchingType() {
        // Arrange
        List<RateLimit> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(RateLimit.class, captured::add);

        // Act
        sut.invokeCreated(new OnCreatedContext(new DarkMode(true)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeTypedOnUpdatedHandlerForMatchingType() {
        // Arrange
        List<RateLimit> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onUpdated(RateLimit.class, captured::add);

        // Act
        sut.invokeUpdated(new OnUpdatedContext(new RateLimit(200)));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeTypedOnUpdatedHandlerForNonMatchingType() {
        // Arrange
        List<RateLimit> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onUpdated(RateLimit.class, captured::add);

        // Act
        sut.invokeUpdated(new OnUpdatedContext(new DarkMode(true)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeTypedOnDeletedHandlerForMatchingType() {
        // Arrange
        List<RateLimit> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onDeleted(RateLimit.class, captured::add);

        // Act
        sut.invokeDeleted(new OnDeletedContext(new RateLimit(100)));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeTypedOnDeletedHandlerForNonMatchingType() {
        // Arrange
        List<RateLimit> captured = new ArrayList<>();
        var sut = new AppSettingEvents()
                .onDeleted(RateLimit.class, captured::add);

        // Act
        sut.invokeDeleted(new OnDeletedContext(new DarkMode(true)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeTypedOnFeatureEnabledHandlerForMatchingType() {
        // Arrange
        List<DarkMode> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(DarkMode.class, captured::add);

        // Act
        sut.invokeFeatureEnabled(new OnFeatureEnabledContext(new DarkMode(true)));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeTypedOnFeatureEnabledHandlerForNonMatchingType() {
        // Arrange
        List<DarkMode> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(DarkMode.class, captured::add);

        // Act
        sut.invokeFeatureEnabled(new OnFeatureEnabledContext(new NewCheckout(true)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeTypedOnFeatureDisabledHandlerForMatchingType() {
        // Arrange
        List<DarkMode> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled(DarkMode.class, captured::add);

        // Act
        sut.invokeFeatureDisabled(new OnFeatureDisabledContext(new DarkMode(false)));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeTypedOnFeatureDisabledHandlerForNonMatchingType() {
        // Arrange
        List<DarkMode> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled(DarkMode.class, captured::add);

        // Act
        sut.invokeFeatureDisabled(new OnFeatureDisabledContext(new NewCheckout(false)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeTypedHandlerRegisteredWithInterface() {
        // Arrange
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(FeatureFlag.class, captured::add);

        // Act
        sut.invokeCreated(new OnCreatedContext(new DarkMode(true)));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeInterfaceTypedHandlerForNonMatchingType() {
        // Arrange
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(FeatureFlag.class, captured::add);

        // Act
        sut.invokeCreated(new OnCreatedContext(new RateLimit(100)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeMultipleGlobalHandlers() {
        // Arrange
        List<String> log = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> log.add("first"))
                .onCreated(ctx -> log.add("second"));

        // Act
        sut.invokeCreated(new OnCreatedContext(new RateLimit(100)));

        // Assert
        assertThat(log).containsExactly("first", "second");
    }

    @Test
    void invokeBothGlobalAndTypedHandlers() {
        // Arrange
        List<String> log = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> log.add("global"))
                .onCreated(RateLimit.class, s -> log.add("typed"));

        // Act
        sut.invokeCreated(new OnCreatedContext(new RateLimit(100)));

        // Assert
        assertThat(log).containsExactly("global", "typed");
    }

    @Test
    void supportFluentChaining() {
        // Arrange & Act
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(ctx -> {})
                .onCreated(RateLimit.class, s -> {})
                .onUpdated(ctx -> {})
                .onUpdated(RateLimit.class, s -> {})
                .onDeleted(ctx -> {})
                .onDeleted(RateLimit.class, s -> {})
                .onFeatureEnabled(ctx -> {})
                .onFeatureEnabled(DarkMode.class, f -> {})
                .onFeatureDisabled(ctx -> {})
                .onFeatureDisabled(DarkMode.class, f -> {});

        assertThat(sut).isNotNull();
    }

    @Test
    void ignoreNullGlobalHandlers() {
        // Arrange & Act
        AppSettingEvents sut = new AppSettingEvents()
                .onCreated(null)
                .onDeleted(null)
                .onUpdated(null)
                .onFeatureEnabled(null)
                .onFeatureDisabled(null);

        assertThat(sut).isNotNull();
    }

    @Test
    void invokeFeatureEnabledWhenToggleCalledWithEnabledFlag() {
        // Arrange
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(ctx -> captured.add(ctx.featureFlag()));

        // Act
        sut.invokeFeatureToggle(new DarkMode(true));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void invokeFeatureDisabledWhenToggleCalledWithDisabledFlag() {
        // Arrange
        List<FeatureFlag> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureDisabled(ctx -> captured.add(ctx.featureFlag()));

        // Act
        sut.invokeFeatureToggle(new DarkMode(false));

        // Assert
        assertThat(captured).hasSize(1);
    }

    @Test
    void notInvokeAnyHandlerWhenToggleCalledWithNonFeatureFlag() {
        // Arrange
        List<String> log = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(ctx -> log.add("enabled"))
                .onFeatureDisabled(ctx -> log.add("disabled"));

        // Act
        sut.invokeFeatureToggle(new RateLimit(100));

        // Assert
        assertThat(log).isEmpty();
    }

    @Test
    void notInvokeAnyHandlerWhenToggleCalledWithNull() {
        // Arrange
        List<String> log = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .onFeatureEnabled(ctx -> log.add("enabled"))
                .onFeatureDisabled(ctx -> log.add("disabled"));

        // Act
        sut.invokeFeatureToggle(null);

        // Assert
        assertThat(log).isEmpty();
    }
}