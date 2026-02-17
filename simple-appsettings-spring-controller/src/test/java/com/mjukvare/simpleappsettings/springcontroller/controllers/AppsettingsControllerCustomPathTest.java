package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AppSettingInfo;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppsettingsController.class)
@TestPropertySource(properties = "simple-appsettings.controller.base-path=/api/mysettings")
class AppsettingsControllerCustomPathTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppSettingManager appSettingManager;

    @Test
    void shouldRespondOnCustomBasePath() throws Exception {
        // Arrange
        when(appSettingManager.list()).thenReturn(List.of(
                new AppSettingInfo("test-feature", "Custom path feature")
        ));

        // Act & Assert - custom path should work
        mockMvc.perform(get("/api/mysettings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].name", is("test-feature")));
    }

    @Test
    void shouldNotRespondOnDefaultPathWhenCustomPathConfigured() throws Exception {
        // Act & Assert - default path should return 404
        mockMvc.perform(get("/api/appsettings"))
                .andExpect(status().isNotFound());
    }
}