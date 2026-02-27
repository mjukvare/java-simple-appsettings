package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AppSettingInfo;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiListResponse;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${simple-appsettings.controller.base-path:/api/appsettings}")
public class AppsettingsController {

    private final Logger log = LoggerFactory.getLogger(AppsettingsController.class);
    private final AppSettingManager manager;

    public AppsettingsController(AppSettingManager manager) {
        this.manager = manager;
    }

    @GetMapping
    public ResponseEntity<ApiListResponse<AppSettingInfo>> list() {
        List<AppSettingInfo> settings = manager.list();
        return ResponseEntity.ok(new ApiListResponse<>(settings));
    }

    @PostMapping("feature/toggle")
    public ResponseEntity<ApiResponse<Boolean>> toggleFeature(@RequestBody ToggleFeatureRequest request) {
        log.debug("Toggling feature: {}", request.feature());
        try {
            manager.toggle(request.feature(), request.enabled());
            return ResponseEntity.ok(new ApiResponse<>(request.enabled()));
        } catch (MissingAppSettingException e) {
            log.warn("Feature not found: {}", request.feature());
            return ResponseEntity.notFound().build();
        }
    }

    public record ToggleFeatureRequest(
            String feature,
            boolean enabled
    ) { }
}