package com.mjukvare.samplespringapp.appevents;

import com.mjukvare.simpleappsettings.core.FeatureFlag;
import org.springframework.context.ApplicationEvent;

public class DarkModeEnabledEvent extends ApplicationEvent {
    private final FeatureFlag featureFlag;

    public DarkModeEnabledEvent(FeatureFlag featureFlag, Object source) {
        super(source);
        this.featureFlag = featureFlag;
    }

    public FeatureFlag featureFlag() {
        return featureFlag;
    }
}
