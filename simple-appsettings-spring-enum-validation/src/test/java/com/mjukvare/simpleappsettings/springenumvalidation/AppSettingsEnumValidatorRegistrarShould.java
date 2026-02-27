package com.mjukvare.simpleappsettings.springenumvalidation;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.FeatureFlag;
import com.mjukvare.simpleappsettings.core.SettingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.SimpleBeanDefinitionRegistry;
import org.springframework.core.type.AnnotationMetadata;

import static org.assertj.core.api.Assertions.assertThat;

class AppSettingsEnumValidatorRegistrarShould {

    record SomeSetting(String value) implements AppSetting {}

    @EnableAppSettingEnumValidation({SingleEnum.class})
    static class SingleEnumConfig {}

    @EnableAppSettingEnumValidation({SingleEnum.class, AnotherEnum.class})
    static class MultiEnumConfig {}

    enum SingleEnum {
        @SettingType(FeatureFlag.class) DARK_MODE
    }

    enum AnotherEnum {
        @SettingType(SomeSetting.class) FILE_ID
    }

    @Test
    void registerBeanDefinitionForDeclaredEnum() {
        var registry = new SimpleBeanDefinitionRegistry();

        new AppSettingsEnumValidatorRegistrar().registerBeanDefinitions(
                AnnotationMetadata.introspect(SingleEnumConfig.class), registry);

        assertThat(registry.containsBeanDefinition("appSettingsEnum_" + SingleEnum.class.getName())).isTrue();
    }

    @Test
    void registerBeanDefinitionForEachEnum() {
        var registry = new SimpleBeanDefinitionRegistry();

        new AppSettingsEnumValidatorRegistrar().registerBeanDefinitions(
                AnnotationMetadata.introspect(MultiEnumConfig.class), registry);

        assertThat(registry.containsBeanDefinition("appSettingsEnum_" + SingleEnum.class.getName())).isTrue();
        assertThat(registry.containsBeanDefinition("appSettingsEnum_" + AnotherEnum.class.getName())).isTrue();
    }

    @Test
    void notRegisterDuplicateWhenSameEnumDeclaredTwice() {
        var registry = new SimpleBeanDefinitionRegistry();
        var registrar = new AppSettingsEnumValidatorRegistrar();
        var metadata = AnnotationMetadata.introspect(SingleEnumConfig.class);

        registrar.registerBeanDefinitions(metadata, registry);
        registrar.registerBeanDefinitions(metadata, registry);

        assertThat(registry.getBeanDefinitionNames())
                .filteredOn(name -> name.contains("SingleEnum"))
                .hasSize(1);
    }
}