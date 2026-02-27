package com.mjukvare.simpleappsettings.core;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AppSettingShould {

    @Test
    void beImplementableAsARecord() {
        AppSetting setting = new TestAppSetting(42);

        assertThat(setting).isInstanceOf(AppSetting.class);
    }

    @Test
    void allowDirectFieldAccess() {
        var setting = new TestAppSetting(123);

        assertThat(setting.value()).isEqualTo(123);
    }
}