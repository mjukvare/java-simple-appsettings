package com.mjukvare.simpleappsettings.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class FeatureFlagShould {

    @Test
    void provideEnabledState() {
        // Arrange & Act
        FeatureFlag enabled = new DarkMode(true);
        FeatureFlag disabled = new DarkMode(false);

        // Assert
        assertThat(enabled.enabled()).isTrue();
        assertThat(disabled.enabled()).isFalse();
    }

    @Test
    void beAnAppSetting() {
        // Arrange
        FeatureFlag flag = new DarkMode(true);

        // Assert
        assertThat(flag).isInstanceOf(AppSetting.class);
        assertThat(flag.getName()).isEqualTo("dark-mode");
    }

    @Test
    void allowMultipleFeatureFlags() {
        // Arrange
        FeatureFlag darkMode = new DarkMode(true);
        FeatureFlag newCheckout = new NewCheckout(false);

        // Assert - each has its own identity
        assertThat(darkMode.getName()).isEqualTo("dark-mode");
        assertThat(newCheckout.getName()).isEqualTo("new-checkout");
        assertThat(darkMode.enabled()).isTrue();
        assertThat(newCheckout.enabled()).isFalse();
    }

    @SettingType("dark-mode")
    record DarkMode(boolean enabled) implements FeatureFlag {
        @Override
        public String getDescription() {
            return "Dark mode theme";
        }
    }

    @SettingType("new-checkout")
    record NewCheckout(boolean enabled) implements FeatureFlag {}
}