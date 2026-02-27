package com.mjukvare.simpleappsettings.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class FeatureFlagShould {

    @Test
    void provideEnabledState() {
        assertThat(new FeatureFlag(true).enabled()).isTrue();
        assertThat(new FeatureFlag(false).enabled()).isFalse();
    }

    @Test
    void beAnAppSetting() {
        assertThat(new FeatureFlag(true)).isInstanceOf(AppSetting.class);
    }

    @Test
    void toggleToOppositeState() {
        assertThat(new FeatureFlag(true).toggle().enabled()).isFalse();
        assertThat(new FeatureFlag(false).toggle().enabled()).isTrue();
    }
}