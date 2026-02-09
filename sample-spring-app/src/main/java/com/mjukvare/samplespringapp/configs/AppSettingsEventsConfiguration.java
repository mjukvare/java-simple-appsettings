package com.mjukvare.samplespringapp.configs;

import com.mjukvare.samplespringapp.controllers.DarkModeFeature;
import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingEvents;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Configuration
public class AppSettingsEventsConfiguration {
    public AppSettingsEventsConfiguration(AppSettingManager manager, ApplicationEventPublisher publisher) {
        this.manager = manager;
        this.publisher = publisher;
    }

    private final Logger logger = LoggerFactory.getLogger(AppSettingsEventsConfiguration.class);
    private final AppSettingManager manager;
    private final ApplicationEventPublisher publisher;

    @PostConstruct
    public AppSettingManager setAppSettingsEvents() {
        manager.setEvents(
                new AppSettingEvents()
                        .onUpdated(onUpdatedContext -> logger.info("{} was updated", onUpdatedContext.setting().getClass().getSimpleName()))
                        .onFeatureEnabled(DarkModeFeature.class, setting -> publisher.publishEvent(new AppSettingEnabledEvent(setting, this)))
        );

        return manager;
    }
}

@Component
class OnAppEventEnabledListener {
    private final Logger logger = LoggerFactory.getLogger(OnAppEventEnabledListener.class);

    @EventListener
    public void doThings(AppSettingEnabledEvent event) {
        logger.info("Enabled event received for {}", event.getSetting().getClass().getSimpleName());
    }
}

class AppSettingEnabledEvent extends ApplicationEvent {
    public AppSettingEnabledEvent(AppSetting type, Object source) {
        super(source);
        this.type = type;
    }

    private final AppSetting type;

    public AppSetting getSetting() {
        return type;
    }
}