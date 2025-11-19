package com.mjukvare.simpleappsettings.core;

import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;

import java.util.List;
import java.util.Optional;

/**
 * A class for managing app settings with backing setting store, see {@link SettingsStore}.
 */
public class AppSettingsManager {
    public AppSettingsManager(SettingsStore store) {
        this.store = store;
    }

    private final SettingsStore store;

    public <T extends Parameters> AppSetting<T> createNew(T parameters, String description) {
        if (parameters == null) throw new IllegalArgumentException("parameters cannot be null");

        AppSetting<T> appSetting = new AppSetting<>(parameters, true, description);
        store.save(appSetting);

        return appSetting;
    }

    public void delete(Class<? extends Parameters> type) {
        AppSetting<Parameters> appSetting = get(type);
        store.delete(appSetting);
    }

    /**
     * Enables the app setting of the given type.
     *
     * @param type
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public void enable(Class<? extends Parameters> type) {
        AppSetting<Parameters> appSetting = get(type);

        appSetting.setEnabled(true);
        store.save(appSetting);
    }

    /**
     * Disables the app setting of the given type.
     *
     * @param type
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public void disable(Class<? extends Parameters> type) {
        AppSetting<Parameters> appSetting = get(type);

        appSetting.setEnabled(false);
        store.save(appSetting);
    }

    /**
     * Returns the app setting of the given type.
     * @param type
     * @return the app setting of the given type.
     *
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public AppSetting<Parameters> get(Class<? extends Parameters> type) {
        return get(type.getSimpleName());
    }

    public AppSetting<Parameters> get(String appsettingName) {
        Optional<AppSetting<Parameters>> optional = store.find(appsettingName);
        if (optional.isEmpty()) throw new MissingAppSettingException(appsettingName);

        return optional.get();
    }

    /**
     * Find alle app settings.
     * @return a list of all app settings available, enabled or disabled.
     */
    public List<AppSetting<Parameters>> list() {
        return store.findAll();
    }

    public boolean isEnabled(Class<? extends Parameters> type) {
        AppSetting<Parameters> appSetting = get(type);
        return appSetting.isEnabled();
    }

    /**
     * Update the app setting's parameters.
     * @param parameters the new parameters.
     *
     * @throws MissingAppSettingException if the app setting cannot be found in the store.
     */
    public <T extends Parameters> void updateParameters(T parameters) {
        if (parameters == null) throw new IllegalArgumentException("parameters cannot be null");
        AppSetting<Parameters> appSetting = get(parameters.getClass());

        appSetting.setParameters(parameters);
        store.save(appSetting);
    }
}
