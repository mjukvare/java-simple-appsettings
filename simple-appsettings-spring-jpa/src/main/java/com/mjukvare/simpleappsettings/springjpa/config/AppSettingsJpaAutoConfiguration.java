package com.mjukvare.simpleappsettings.springjpa.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.DefaultAppSettingManager;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springjpa.AppSettingRepository;
import com.mjukvare.simpleappsettings.springjpa.JpaSettingsStore;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * Spring Boot Auto-configuration for App Settings JPA integration.
 *
 * <p>This configuration is automatically imported when using {@code @EnableSimpleAppSettings}.
 * It can also be excluded if custom configuration is needed:
 * {@code @SpringBootApplication(exclude = AppSettingsAutoConfiguration.class)}
 *
 * <p><strong>Note:</strong> This AutoConfiguration does NOT enable entity scanning or repository detection.
 * Use the {@code @EnableSimpleAppSettings} annotation on your application class to enable these features.
 */
@AutoConfiguration
@ConditionalOnClass({DefaultAppSettingManager.class, AppSettingRepository.class})
@EnableConfigurationProperties(AppSettingsProperties.class)
@ComponentScan(basePackages = "com.mjukvare.simpleappsettings.springjpa")
public class AppSettingsJpaAutoConfiguration {

    /**
     * Creates the AppSettingsManager bean if not already present.
     * Uses the JpaSettingsStore for persistence.
     */
    @Bean
    @ConditionalOnMissingBean
    public AppSettingManager appSettingsManager(SettingsStore jpaSettingsStore) {
        return new DefaultAppSettingManager(jpaSettingsStore);
    }

    @Bean
    @ConditionalOnMissingBean
    public SettingsStore jpaSettingsStore(AppSettingRepository repository, ObjectMapper objectMapper) {
        return new JpaSettingsStore(repository, objectMapper);
    }

    /**
     * Configures Hibernate to use a custom physical naming strategy that allows
     * overriding the table name via configuration properties.
     */
    @Bean
    @ConditionalOnMissingBean(name = "appSettingsNamingStrategyCustomizer")
    @ConditionalOnClass(name = "org.hibernate.boot.model.naming.PhysicalNamingStrategy")
    public HibernatePropertiesCustomizer appSettingsNamingStrategyCustomizer(AppSettingsProperties properties) {
        return hibernateProperties -> {
            // Create our custom naming strategy with the configured table name
            // and delegate to Hibernate's default strategy for other tables
            AppSettingsPhysicalNamingStrategy namingStrategy = new AppSettingsPhysicalNamingStrategy(
                    properties.getTableName(),
                    new CamelCaseToUnderscoresNamingStrategy()
            );
            hibernateProperties.put("hibernate.physical_naming_strategy", namingStrategy);
        };
    }

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper simpleAppsettingsObjectMapper() {
        return new ObjectMapper()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .registerModule(new JavaTimeModule());
    }
}
