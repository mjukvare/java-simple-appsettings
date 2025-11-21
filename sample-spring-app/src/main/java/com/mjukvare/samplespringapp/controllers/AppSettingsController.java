package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.NullParameters;
import com.mjukvare.simpleappsettings.core.Parameters;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/appsettings2")
public class AppSettingsController {

    public AppSettingsController(AppSettingManager manager) {
        this.manager = manager;
    }

    private final AppSettingManager manager;

    @PostMapping
    public ResponseEntity<Void> create() {
        var appsetting = new FileIdAppSetting(true, "test");
        manager.save(appsetting);

        return ResponseEntity.created(URI.create("/api/%s".formatted(appsetting.getName()))).build();
    }

    @GetMapping("/{name}")
    public ResponseEntity<AppSetting> get(@PathVariable String name) {
        AppSetting appsetting = manager.get(FileIdAppSetting.class);
        return ResponseEntity.ok(appsetting);
    }

    private record DemoParameters(String value) implements Parameters {
    }
}

class FileIdAppSetting extends AppSetting {
    public FileIdAppSetting(boolean enabled, String description) {
        super(NullParameters.empty(), enabled, description);
    }
}