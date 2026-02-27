package com.mjukvare.samplespringapp.appevents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class OnDarkModeEnabledListener {
    private final Logger logger = LoggerFactory.getLogger(OnDarkModeEnabledListener.class);

    @EventListener
    public void handle(DarkModeEnabledEvent event) {
        logger.info("Dark mode enabled: {}", event.featureFlag().enabled());
    }
}
