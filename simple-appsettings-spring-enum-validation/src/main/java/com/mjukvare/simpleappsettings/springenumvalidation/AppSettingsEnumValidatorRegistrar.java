package com.mjukvare.simpleappsettings.springenumvalidation;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.type.AnnotationMetadata;

/**
 * {@link ImportBeanDefinitionRegistrar} backing {@link EnableAppSettingEnumValidation}.
 *
 * <p>Reads the {@code value} attribute of the annotation and registers one
 * {@link AppSettingsEnum} bean definition per declared enum class. Bean names are
 * derived from the fully qualified class name to avoid collisions when multiple
 * enums are registered.
 *
 * <p>This class is not intended for direct use. Use {@link EnableAppSettingEnumValidation}
 * instead.
 */
class AppSettingsEnumValidatorRegistrar implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata,
                                        @NonNull BeanDefinitionRegistry registry) {
        AnnotationAttributes attributes = AnnotationAttributes.fromMap(
                metadata.getAnnotationAttributes(EnableAppSettingEnumValidation.class.getName()));

        if (attributes == null) {
            return;
        }

        for (Class<?> enumClass : attributes.getClassArray("value")) {
            @SuppressWarnings("unchecked")
            Class<? extends Enum<?>> typedClass = (Class<? extends Enum<?>>) enumClass;

            String beanName = "appSettingsEnum%s".formatted(enumClass.getName());
            if (registry.containsBeanDefinition(beanName)) {
                continue;
            }

            registry.registerBeanDefinition(beanName,
                    BeanDefinitionBuilder
                            .genericBeanDefinition(AppSettingsEnum.class, () -> AppSettingsEnum.of(typedClass))
                            .getBeanDefinition());
        }
    }
}