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
        // Arrange
        var registry = new SimpleBeanDefinitionRegistry();

        new AppSettingsEnumValidatorRegistrar().registerBeanDefinitions(
                AnnotationMetadata.introspect(SingleEnumConfig.class), registry);

        // Act
        boolean actual = registry.containsBeanDefinition("appSettingsEnum" + SingleEnum.class.getName());

        // Assert
        assertThat(actual).isTrue();
    }

    @Test
    void registerBeanDefinitionForEachEnum() {
        // Arrange
        var registry = new SimpleBeanDefinitionRegistry();

        new AppSettingsEnumValidatorRegistrar().registerBeanDefinitions(
                AnnotationMetadata.introspect(MultiEnumConfig.class), registry);

        registry.containsBeanDefinition("appSettingsEnum" + SingleEnum.class.getName());

        // Act
        boolean actual1 = registry.containsBeanDefinition("appSettingsEnum" + AnotherEnum.class.getName());

        // Assert
        assertThat(actual1).isTrue();
    }

    @Test
    void notRegisterDuplicateWhenSameEnumDeclaredTwice() {
        // Arrange
        var registry = new SimpleBeanDefinitionRegistry();
        var registrar = new AppSettingsEnumValidatorRegistrar();
        AnnotationMetadata metadata = AnnotationMetadata.introspect(SingleEnumConfig.class);

        registrar.registerBeanDefinitions(metadata, registry);

        // Act
        registrar.registerBeanDefinitions(metadata, registry);

        // Assert
        assertThat(registry.getBeanDefinitionNames())
                .filteredOn(name -> name.contains("SingleEnum"))
                .hasSize(1);
    }
}