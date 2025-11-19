package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingsManager;
import com.mjukvare.simpleappsettings.core.Parameters;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/appsettings2")
public class AppSettingsController {

    public AppSettingsController(AppSettingsManager manager) {
        this.manager = manager;
    }

    private final AppSettingsManager manager;

    @PostMapping
    public ResponseEntity<Void> create() {
        AppSetting<DemoParameters> appsetting = manager.createNew(new DemoParameters("test"), "test");
        return ResponseEntity.created(URI.create("/api/%s".formatted(appsetting.getName()))).build();
    }

    @GetMapping("/{name}")
    public ResponseEntity<AppSetting<?>> get(@PathVariable String name) {
        AppSetting<Parameters> appsetting = manager.get(DemoParameters.class);
        return ResponseEntity.ok(appsetting);
    }

    private record DemoParameters(String value) implements Parameters {
    }
}
