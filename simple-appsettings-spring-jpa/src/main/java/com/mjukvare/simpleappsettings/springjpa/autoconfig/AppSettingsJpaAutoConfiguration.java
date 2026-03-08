package com.mjukvare.simpleappsettings.springjpa.autoconfig;

import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import com.mjukvare.simpleappsettings.core.AppSettingEvents;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.DefaultAppSettingManager;
import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.core.events.*;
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

import java.util.List;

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

    private final Logger log = LoggerFactory.getLogger(AppSettingsJpaAutoConfiguration.class);

    /**
     * Collects all handler beans from the context and assembles the event dispatcher.
     * Spring injects empty lists when no beans of a handler type are present.
     */
    @Bean
    @ConditionalOnMissingBean
    public AppSettingEvents appSettingEvents(
            List<OnCreatedHandler> onCreated,
            List<OnUpdatedHandler> onUpdated,
            List<OnDeletedHandler> onDeleted,
            List<OnFeatureEnabledHandler> onFeatureEnabled,
            List<OnFeatureDisabledHandler> onFeatureDisabled) {
        log.info("Initializing AppSettings events");

        AppSettingEvents events = new AppSettingEvents();

        for (OnCreatedHandler onCreatedHandler : onCreated) {
            log.debug("Registering OnCreatedHandler: {}", onCreatedHandler.getClass().getName());
            events.addHandler(onCreatedHandler);
        }

        for (OnUpdatedHandler onUpdatedHandler : onUpdated) {
            log.debug("Registering OnUpdatedHandler: {}", onUpdatedHandler.getClass().getName());
            events.addHandler(onUpdatedHandler);
        }
        for (OnDeletedHandler onDeletedHandler : onDeleted) {
            log.debug("Registering OnDeletedHandler: {}", onDeletedHandler.getClass().getName());
            events.addHandler(onDeletedHandler);
        }
        for (OnFeatureEnabledHandler onFeatureEnabledHandler : onFeatureEnabled) {
            log.debug("Registering OnFeatureEnabledHandler: {}", onFeatureEnabledHandler.getClass().getName());
            events.addHandler(onFeatureEnabledHandler);
        }
        for (OnFeatureDisabledHandler onFeatureDisabledHandler : onFeatureDisabled) {
            log.debug("Registering OnFeatureDisabledHandler: {}", onFeatureDisabledHandler.getClass().getName());
            events.addHandler(onFeatureDisabledHandler);
        }

        return events;
    }

    /**
     * Creates the AppSettingsManager bean if not already present.
     * Uses the JpaSettingsStore for persistence.
     */
    @Bean
    @ConditionalOnMissingBean
    public AppSettingManager appSettingsManager(SettingsStore jpaSettingsStore, AppSettingEvents appSettingEvents) {
        return new DefaultAppSettingManager(jpaSettingsStore, appSettingEvents);
    }

    @Bean
    @ConditionalOnMissingBean
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection") // repository bean registered via AppSettingsPackageRegistrar at runtime
    public SettingsStore jpaSettingsStore(AppSettingRepository repository, ObjectMapper objectMapper) {
        return new JpaSettingsStore(repository, objectMapper);
    }

    /**
     * Configures Hibernate to use a custom physical naming strategy that allows
     * overriding the table name via configuration properties.
     */
    @Bean
    @ConditionalOnMissingBean(name = "appSettingsNamingStrategyCustomizer")
    @ConditionalOnClass(PhysicalNamingStrategy.class)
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
