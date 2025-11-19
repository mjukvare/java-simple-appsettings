package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AppSettingsManager;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiListResponse;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiResponse;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.AppSettingItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appsettings")
public class AppsettingsController {
    public AppsettingsController(AppSettingsManager manager) {
        this.manager = manager;
    }

    private final AppSettingsManager manager;

    @GetMapping
    public ResponseEntity<ApiListResponse<AppSettingItem>> get() {
        List<AppSettingItem> appsettings = manager.list().stream()
                .map(as -> new AppSettingItem(
                        as.getName(),
                        as.getDescription(),
                        as.isEnabled(),
                        as.getParameters())
                ).toList();
        return ResponseEntity.ok(new ApiListResponse<>(appsettings));
    }

    @GetMapping("{appsettingName}")
    public ResponseEntity<ApiResponse<AppSettingItem>> getByName(@PathVariable String appsettingName) {
        var appsettings = manager.get(appsettingName);
        if (appsettings == null) {
            return ResponseEntity.notFound().build();
        }

        var item = new AppSettingItem(appsettings.getName(), appsettings.getDescription(), appsettings.isEnabled(), appsettings.getParameters());
        return ResponseEntity.ok(new ApiResponse<>(item));
    }

    @PatchMapping("{appsettingName}/enable")
    public ResponseEntity<Void> enable(@PathVariable String appsettingName) {
        return ResponseEntity.ok().build();
    }

    @PatchMapping("{appsettingName}/disable")
    public ResponseEntity<Void> disable(@PathVariable String appsettingName) {
        return ResponseEntity.ok().build();
    }

}

