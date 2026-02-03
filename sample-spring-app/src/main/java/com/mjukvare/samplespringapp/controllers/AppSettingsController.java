package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.simpleappsettings.core.AbstractAppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.FeatureFlagParameters;
import com.mjukvare.simpleappsettings.core.Parameters;
import com.mjukvare.simpleappsettings.core.exceptions.AlreadyExistsException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/appsettings")
public class AppSettingsController {

    public AppSettingsController(AppSettingManager manager) {
        this.manager = manager;
    }

    private final AppSettingManager manager;

    @PostMapping
    public ResponseEntity<Void> create() {
        var appsetting = new FileIdAppSetting();
        appsetting.setParameters(new FileIdParameters("f1", "path"));

        try {
            manager.save(appsetting);
        } catch (AlreadyExistsException ex) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.created(URI.create("/api/%s".formatted(appsetting.getName()))).build();
    }

    @PostMapping("/feature-flag")
    public ResponseEntity<Void> createFeatureFlag() {
        var appsetting = new AllowThatFeature();
        appsetting.setParameters(new FeatureFlagParameters(true));

        manager.save(appsetting);

        return ResponseEntity.created(URI.create("/api/%s".formatted(appsetting.getName()))).build();
    }
}

class FileIdAppSetting extends AbstractAppSetting<FileIdParameters> { }
record FileIdParameters(String fileId, String path) implements Parameters { }

class AllowThatFeature extends AbstractAppSetting<FeatureFlagParameters> { }