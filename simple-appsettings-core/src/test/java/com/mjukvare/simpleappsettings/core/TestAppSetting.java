package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.testparameters.TestParameters;

public class TestAppSetting extends AbstractAppSetting<TestParameters> {
    public TestAppSetting(TestParameters parameters, boolean enabled, String description) {
        this.setParameters(parameters);
        this.setEnabled(enabled);
        this.setDescription(description);
    }
}
