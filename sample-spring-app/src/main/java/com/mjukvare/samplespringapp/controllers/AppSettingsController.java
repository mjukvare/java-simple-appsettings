package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/appsettings")
public class AppSettingsController {

    private final AppSettingManager manager;

    public AppSettingsController(AppSettingManager manager) {
        this.manager = manager;
    }

    @PostMapping
    public ResponseEntity<Void> create() {
        var setting = new FileIdSetting("f1", "path");

        try {
            manager.save(setting);
        } catch (AlreadyExistsException ex) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.created(URI.create("/api/appsettings/%s".formatted(setting.getName()))).build();
    }

    @PostMapping("/feature-flag")
    public ResponseEntity<Void> createFeatureFlag() {
        var setting = new DarkModeFeature(true);

        try {
            manager.save(setting);
        } catch (AlreadyExistsException ex) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.created(URI.create("/api/appsettings/%s".formatted(setting.getName()))).build();
    }

    @PostMapping("/feature-flag/dark-mode/update")
    public ResponseEntity<Void> updateFeatureFlag(@RequestBody FeatureFlagToggle request) {
        // Update by replacement
        var darkmode = new DarkModeFeature(request.enabled());
        manager.update(darkmode);

        return ResponseEntity.ok().build();
    }

    public record FeatureFlagToggle(boolean enabled) {}
}
