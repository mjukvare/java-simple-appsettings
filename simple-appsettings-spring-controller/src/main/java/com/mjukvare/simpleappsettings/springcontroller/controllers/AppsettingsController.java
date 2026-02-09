package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiListResponse;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.AppSettingStatusItem;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("${simple-appsettings.controller.base-path:/api/appsettings}")
public class AppsettingsController {

    private final AppSettingManager manager;

    public AppsettingsController(AppSettingManager manager) {
        this.manager = manager;
    }

    @GetMapping
    public ResponseEntity<ApiListResponse<AppSettingStatusItem>> list() {
        List<AppSettingStatusItem> settings = manager.list().stream()
                .map(setting -> new AppSettingStatusItem(
                        setting.getName(),
                        setting.getClass().getSimpleName()))
                .toList();
        return ResponseEntity.ok(new ApiListResponse<>(settings));
    }

}