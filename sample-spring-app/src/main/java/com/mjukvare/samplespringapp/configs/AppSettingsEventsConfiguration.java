package com.mjukvare.samplespringapp.configs;

import com.mjukvare.samplespringapp.appevents.DarkModeEnabledEvent;
import com.mjukvare.simpleappsettings.core.ForSetting;
import com.mjukvare.simpleappsettings.core.events.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppSettingsEventsConfiguration {

    @Bean
    public OnUpdatedHandler auditOnUpdate() {
        return new AuditOnUpdated();
    }

    @Bean
    public OnFeatureEnabledHandler darkModeEnabled(ApplicationEventPublisher publisher) {
        return new DarkModeEnabled(publisher);
    }

    @Bean
    public OnFeatureDisabledHandler darkModeDisabled() {
        return new DarkModeDisabled();
    }

    static class AuditOnUpdated implements OnUpdatedHandler {
        private static final Logger log = LoggerFactory.getLogger(AuditOnUpdated.class);

        @Override
        public void handle(OnUpdatedContext ctx) {
            log.info("{} was updated", ctx.name());
        }
    }

    @ForSetting("DARK_MODE")
    static class DarkModeEnabled implements OnFeatureEnabledHandler {
        private final ApplicationEventPublisher publisher;

        DarkModeEnabled(ApplicationEventPublisher publisher) {
            this.publisher = publisher;
        }

        @Override
        public void handle(OnFeatureEnabledContext ctx) {
            publisher.publishEvent(new DarkModeEnabledEvent(ctx.featureFlag(), this));
        }
    }

    @ForSetting("DARK_MODE")
    static class DarkModeDisabled implements OnFeatureDisabledHandler {
        private static final Logger log = LoggerFactory.getLogger(DarkModeDisabled.class);

        @Override
        public void handle(OnFeatureDisabledContext ctx) {
            log.info("Dark mode disabled: {}", ctx.featureFlag().enabled());
        }
    }
}