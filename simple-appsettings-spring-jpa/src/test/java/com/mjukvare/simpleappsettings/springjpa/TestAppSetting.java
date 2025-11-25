package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AbstractAppSetting;

public class TestAppSetting extends AbstractAppSetting<TestParameters> {
    public TestAppSetting(TestParameters parameters, boolean enabled, String description) {
        this.setParameters(parameters);
        this.setEnabled(enabled);
        this.setDescription(description);
    }
}
