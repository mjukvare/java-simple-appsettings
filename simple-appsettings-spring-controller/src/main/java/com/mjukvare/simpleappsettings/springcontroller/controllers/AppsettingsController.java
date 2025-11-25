package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiListResponse;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.ApiResponse;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.AppSettingItem;
import com.mjukvare.simpleappsettings.springcontroller.apicontracts.AppSettingStatusItem;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${simple-appsettings.controller.base-path:/api/appsettings}")
public class AppsettingsController {
    public AppsettingsController(AppSettingManager manager) {
        this.manager = manager;
    }

    private final AppSettingManager manager;

    @GetMapping
    public ResponseEntity<ApiListResponse<AppSettingStatusItem>> get() {
        List<AppSettingStatusItem> appsettings = manager.list().stream()
                .map(as -> new AppSettingStatusItem(
                        as.getName(),
                        as.isEnabled())
                ).toList();
        return ResponseEntity.ok(new ApiListResponse<>(appsettings));
    }

    @GetMapping("{appsettingName}")
    public ResponseEntity<ApiResponse<AppSettingItem>> getByName(@PathVariable("appsettingName") String appsettingName) {
        try {
            AppSetting appsettings = manager.get(appsettingName);
            var item = new AppSettingItem(
                    appsettings.getName(),
                    appsettings.getDescription(),
                    appsettings.isEnabled(),
                    appsettings.getRawParameters()
            );
            return ResponseEntity.ok(new ApiResponse<>(item));
        } catch (MissingAppSettingException ex) {
            return ResponseEntity.of(notFound(appsettingName)).build();
        }
    }

    @PatchMapping("{appsettingName}/enable")
    public ResponseEntity<Void> enable(@PathVariable("appsettingName") String appsettingName) {
        try {
            AppSetting appsettings = manager.get(appsettingName);
            manager.enable(appsettings.getClass());

            return ResponseEntity.noContent().build();
        } catch (MissingAppSettingException ex) {
            return ResponseEntity.of(notFound(appsettingName)).build();
        }
    }

    @PatchMapping("{appsettingName}/disable")
    public ResponseEntity<Void> disable(@PathVariable("appsettingName") String appsettingName) {
        try {
            AppSetting appsettings = manager.get(appsettingName);
            manager.disable(appsettings.getClass());

            return ResponseEntity.noContent().build();
        } catch (MissingAppSettingException ex) {
            return ResponseEntity.of(notFound(appsettingName)).build();
        }
    }

    private static ProblemDetail notFound(String appsettingName) {
        ProblemDetail problem = ProblemDetail.forStatus(404);
        problem.setTitle("App setting not found");
        problem.setDetail("No app setting by the name '%s' was found".formatted(appsettingName));

        return problem;
    }

}

