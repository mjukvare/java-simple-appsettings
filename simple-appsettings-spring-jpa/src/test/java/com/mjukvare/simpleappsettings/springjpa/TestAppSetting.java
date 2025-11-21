package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSetting;

public class TestAppSetting extends AppSetting {
    public TestAppSetting(TestParameters parameters, boolean enabled, String description) {
        super(parameters, enabled, description);
    }
}
