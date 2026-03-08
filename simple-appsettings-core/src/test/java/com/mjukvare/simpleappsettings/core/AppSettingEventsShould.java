package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.events.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AppSettingEventsShould {

    record RateLimit(int maxRequests) implements AppSetting {}

    @Test
    void invokeGlobalOnCreatedHandler() {
        // Arrange
        List<String> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnCreatedHandler) ctx -> captured.add(ctx.name()));

        // Act
        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        // Assert
        assertThat(captured).containsExactly("RATE_LIMIT");
    }

    @Test
    void invokeGlobalOnUpdatedHandler() {
        // Arrange
        List<String> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnUpdatedHandler) ctx -> captured.add(ctx.name()));

        // Act
        sut.invokeUpdated(new OnUpdatedContext("RATE_LIMIT", new RateLimit(200)));

        // Assert
        assertThat(captured).containsExactly("RATE_LIMIT");
    }

    @Test
    void invokeGlobalOnDeletedHandler() {
        // Arrange
        List<String> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnDeletedHandler) ctx -> captured.add(ctx.name()));

        // Act
        sut.invokeDeleted(new OnDeletedContext("RATE_LIMIT", new RateLimit(100)));

        // Assert
        assertThat(captured).containsExactly("RATE_LIMIT");
    }

    @Test
    void invokeGlobalOnFeatureEnabledHandler() {
        // Arrange
        List<Boolean> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnFeatureEnabledHandler) ctx -> captured.add(ctx.featureFlag().enabled()));

        // Act
        sut.invokeFeatureEnabled(new OnFeatureEnabledContext("DARK_MODE", new FeatureFlag(true)));

        // Assert
        assertThat(captured).containsExactly(true);
    }

    @Test
    void invokeGlobalOnFeatureDisabledHandler() {
        // Arrange
        List<Boolean> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnFeatureDisabledHandler) ctx -> captured.add(ctx.featureFlag().enabled()));

        // Act
        sut.invokeFeatureDisabled(new OnFeatureDisabledContext("DARK_MODE", new FeatureFlag(false)));

        // Assert
        assertThat(captured).containsExactly(false);
    }

    @Test
    void invokeScopedOnCreatedHandlerForMatchingName() {
        // Arrange
        List<String> captured = new ArrayList<>();

        @ForSetting("RATE_LIMIT")
        class ScopedHandler implements OnCreatedHandler {
            public void handle(OnCreatedContext ctx) { captured.add(ctx.name()); }
        }

        AppSettingEvents sut = new AppSettingEvents().addHandler(new ScopedHandler());

        // Act
        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        // Assert
        assertThat(captured).containsExactly("RATE_LIMIT");
    }

    @Test
    void notInvokeScopedOnCreatedHandlerForNonMatchingName() {
        // Arrange
        List<String> captured = new ArrayList<>();

        @ForSetting("RATE_LIMIT")
        class ScopedHandler implements OnCreatedHandler {
            public void handle(OnCreatedContext ctx) { captured.add(ctx.name()); }
        }

        AppSettingEvents sut = new AppSettingEvents().addHandler(new ScopedHandler());

        // Act
        sut.invokeCreated(new OnCreatedContext("DARK_MODE", new FeatureFlag(true)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeScopedOnFeatureEnabledHandlerForMatchingName() {
        // Arrange
        List<String> captured = new ArrayList<>();

        @ForSetting("DARK_MODE")
        class ScopedHandler implements OnFeatureEnabledHandler {
            public void handle(OnFeatureEnabledContext ctx) { captured.add(ctx.name()); }
        }

        AppSettingEvents sut = new AppSettingEvents().addHandler(new ScopedHandler());

        // Act
        sut.invokeFeatureEnabled(new OnFeatureEnabledContext("DARK_MODE", new FeatureFlag(true)));

        // Assert
        assertThat(captured).containsExactly("DARK_MODE");
    }

    @Test
    void notInvokeScopedOnFeatureEnabledHandlerForNonMatchingName() {
        // Arrange
        List<String> captured = new ArrayList<>();

        @ForSetting("DARK_MODE")
        class ScopedHandler implements OnFeatureEnabledHandler {
            public void handle(OnFeatureEnabledContext ctx) { captured.add(ctx.name()); }
        }

        AppSettingEvents sut = new AppSettingEvents().addHandler(new ScopedHandler());

        // Act
        sut.invokeFeatureEnabled(new OnFeatureEnabledContext("NEW_CHECKOUT", new FeatureFlag(true)));

        // Assert
        assertThat(captured).isEmpty();
    }

    @Test
    void invokeMultipleHandlers() {
        // Arrange
        List<String> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnCreatedHandler) ctx -> captured.add("first"))
                .addHandler((OnCreatedHandler) ctx -> captured.add("second"));

        // Act
        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        // Assert
        assertThat(captured).containsExactly("first", "second");
    }

    @Test
    void invokeBothGlobalAndScopedHandlers() {
        // Arrange
        List<String> captured = new ArrayList<>();

        @ForSetting("RATE_LIMIT")
        class ScopedHandler implements OnCreatedHandler {
            public void handle(OnCreatedContext ctx) { captured.add("scoped"); }
        }

        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnCreatedHandler) ctx -> captured.add("global"))
                .addHandler(new ScopedHandler());

        // Act
        sut.invokeCreated(new OnCreatedContext("RATE_LIMIT", new RateLimit(100)));

        // Assert
        assertThat(captured).containsExactly("global", "scoped");
    }

    @Test
    void invokeFeatureEnabledHandlerWhenToggleCalledWithEnabledFlag() {
        // Arrange
        List<Boolean> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnFeatureEnabledHandler) ctx -> captured.add(ctx.featureFlag().enabled()));

        // Act
        sut.invokeFeatureToggle("DARK_MODE", new FeatureFlag(true));

        // Assert
        assertThat(captured).containsExactly(true);
    }

    @Test
    void invokeFeatureDisabledHandlerWhenToggleCalledWithDisabledFlag() {
        // Arrange
        List<Boolean> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnFeatureDisabledHandler) ctx -> captured.add(ctx.featureFlag().enabled()));

        // Act
        sut.invokeFeatureToggle("DARK_MODE", new FeatureFlag(false));

        // Assert
        assertThat(captured).containsExactly(false);
    }

    @Test
    void notInvokeAnyHandlerWhenToggleCalledWithNonFeatureFlag() {
        // Arrange
        List<String> captured = new ArrayList<>();
        AppSettingEvents sut = new AppSettingEvents()
                .addHandler((OnFeatureEnabledHandler) ctx -> captured.add("enabled"))
                .addHandler((OnFeatureDisabledHandler) ctx -> captured.add("disabled"));

        // Act
        sut.invokeFeatureToggle("RATE_LIMIT", new RateLimit(100));

        // Assert
        assertThat(captured).isEmpty();
    }
}