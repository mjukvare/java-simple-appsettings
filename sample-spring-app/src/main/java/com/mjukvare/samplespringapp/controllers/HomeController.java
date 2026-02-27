package com.mjukvare.samplespringapp.controllers;

import com.mjukvare.samplespringapp.Settings;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class HomeController {

    private final AppSettingManager manager;

    public HomeController(AppSettingManager manager) {
        this.manager = manager;
    }

    @GetMapping
    public ResponseEntity<Void> index() {
        if (!manager.enabled(Settings.SOME_FEATURE)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().build();
    }
}
