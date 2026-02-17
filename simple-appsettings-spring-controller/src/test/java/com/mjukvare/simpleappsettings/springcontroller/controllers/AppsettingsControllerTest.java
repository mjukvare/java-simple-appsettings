package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AppSettingInfo;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppsettingsController.class)
class AppsettingsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppSettingManager appSettingManager;

    @Test
    void shouldReturnListOfAppSettings() throws Exception {
        // Arrange
        when(appSettingManager.list()).thenReturn(List.of(
                new AppSettingInfo("feature-1", "First feature"),
                new AppSettingInfo("feature-2", "Second feature")
        ));

        // Act & Assert
        mockMvc.perform(get("/api/appsettings"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].name", is("feature-1")))
                .andExpect(jsonPath("$.data[0].description", is("First feature")))
                .andExpect(jsonPath("$.data[1].name", is("feature-2")))
                .andExpect(jsonPath("$.data[1].description", is("Second feature")));
    }

    @Test
    void shouldReturnEmptyListWhenNoAppSettings() throws Exception {
        // Arrange
        when(appSettingManager.list()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/appsettings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }
}