package com.mjukvare.simpleappsettings.springjpa.autoconfig;

import org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.DefaultAppSettingManager;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springjpa.AppSettingRepository;
import com.mjukvare.simpleappsettings.springjpa.JpaSettingsStore;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.json.JsonMapper;

/**
 * Spring Boot Auto-configuration for App Settings JPA integration.
 *
 * <p>Automatically registers the library's package with Spring Boot's auto-configuration
 * package list so that JPA entity scanning and Spring Data repository detection include
 * {@code AppSettingEntity} and {@code AppSettingRepository} without any extra annotations
 * on the client's application class.
 */
@AutoConfiguration
@ConditionalOnClass({DefaultAppSettingManager.class, AppSettingRepository.class})
@EnableConfigurationProperties(AppSettingsProperties.class)
@Import(AppSettingsPackageRegistrar.class)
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
                    properties.tableName(),
                    new PhysicalNamingStrategySnakeCaseImpl()
            );
            hibernateProperties.put("hibernate.physical_naming_strategy", namingStrategy);
        };
    }

    @Bean
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper simpleAppsettingsObjectMapper() {
        return JsonMapper.builder()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
    }
}
