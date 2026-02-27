package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.samplespringapp.Settings;
import com.mjukvare.samplespringapp.settings.FileIdSetting;
import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.FeatureFlag;
import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiResponse;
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
        try {
            manager.save(Settings.FILE_ID, new FileIdSetting("f1", "path"));
        } catch (AlreadyExistsException ex) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.created(URI.create("/api/appsettings/FILE_ID")).build();
    }

    @PostMapping("/feature-flag")
    public ResponseEntity<Void> createFeatureFlag() {
        try {
            manager.save(Settings.DARK_MODE, new FeatureFlag(true));
        } catch (AlreadyExistsException ex) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.created(URI.create("/api/appsettings/DARK_MODE")).build();
    }

    @PostMapping("/feature-flag/dark-mode/update")
    public ResponseEntity<Void> updateFeatureFlag(@RequestBody FeatureFlagUpdate request) {
        manager.update(Settings.DARK_MODE, new FeatureFlag(request.enabled()));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/fil-id")
    public ResponseEntity<ApiResponse<AppSetting>> getFileId() {
        FileIdSetting flag = manager.get(Settings.FILE_ID);
        return ResponseEntity.ok(new ApiResponse<>(flag));
    }

    @GetMapping("/{name}")
    public ResponseEntity<ApiResponse<AppSetting>> getAppSetting(@PathVariable String name) {
        AppSetting flag = manager.get(Settings.valueOf(name));
        return ResponseEntity.ok(new ApiResponse<>(flag));
    }

    public record FeatureFlagUpdate(boolean enabled) {}
}

