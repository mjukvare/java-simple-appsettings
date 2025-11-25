package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.simpleappsettings.core.AbstractAppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.NullParameters;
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
        var appsetting = new FileIdAppSetting(true, "test");

        try {
            manager.save(appsetting);
        } catch (AlreadyExistsException ex) {
            return ResponseEntity.status(409).build();
        }

        return ResponseEntity.created(URI.create("/api/%s".formatted(appsetting.getName()))).build();
    }
}

class FileIdAppSetting extends AbstractAppSetting {
    public FileIdAppSetting(boolean enabled, String description) {
        super(NullParameters.empty(), enabled, description);
    }
}