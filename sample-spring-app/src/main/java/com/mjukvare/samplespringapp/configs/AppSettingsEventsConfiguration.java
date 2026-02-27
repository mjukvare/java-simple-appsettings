package com.mjukvare.samplespringapp.configs;

import com.mjukvare.samplespringapp.Settings;
import com.mjukvare.samplespringapp.appevents.DarkModeEnabledEvent;
import com.mjukvare.simpleappsettings.core.AppSettingEvents;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppSettingsEventsConfiguration {

    private final Logger logger = LoggerFactory.getLogger(AppSettingsEventsConfiguration.class);
    private final AppSettingManager manager;
    private final ApplicationEventPublisher publisher;

    public AppSettingsEventsConfiguration(AppSettingManager manager, ApplicationEventPublisher publisher) {
        this.manager = manager;
        this.publisher = publisher;
    }

    @PostConstruct
    public void setAppSettingsEvents() {
        manager.setEvents(
                new AppSettingEvents()
                        .onUpdated(ctx -> logger.info("{} was updated", ctx.name()))
                        .onFeatureEnabled(Settings.DARK_MODE, flag -> publisher.publishEvent(new DarkModeEnabledEvent(flag, this)))
                        .onFeatureDisabled(Settings.DARK_MODE, flag -> logger.info("Dark mode disabled: {}", flag.enabled()))
        );
    }
}
