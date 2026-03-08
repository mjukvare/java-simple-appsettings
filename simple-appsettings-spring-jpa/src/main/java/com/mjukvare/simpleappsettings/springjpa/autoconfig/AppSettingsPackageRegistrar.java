package com.mjukvare.simpleappsettings.springjpa.autoconfig;

import org.jspecify.annotations.NonNull;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

/**
 * Registers the library's base package with Spring Boot's auto-configuration package list.
 * This ensures that JPA entity scanning and Spring Data repository detection automatically
 * include {@code com.mjukvare.simpleappsettings.springjpa} without requiring clients to
 * add {@code @EntityScan} or {@code @EnableJpaRepositories} to their application class.
 */
public class AppSettingsPackageRegistrar implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(@NonNull AnnotationMetadata metadata, @NonNull BeanDefinitionRegistry registry) {
        AutoConfigurationPackages.register(registry, "com.mjukvare.simpleappsettings.springjpa");
    }
}