package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.SettingType;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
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
        AppSetting setting1 = new Feature1(true);
        AppSetting setting2 = new Feature2(false);
        when(appSettingManager.list()).thenReturn(List.of(setting1, setting2));

        // Act & Assert
        mockMvc.perform(get("/api/appsettings"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].name", is("feature-1")))
                .andExpect(jsonPath("$.data[0].links", hasSize(1)))
                .andExpect(jsonPath("$.data[0].links[0].rel", is("self")))
                .andExpect(jsonPath("$.data[0].links[0].href", endsWith("/api/appsettings/feature-1")))
                .andExpect(jsonPath("$.data[1].name", is("feature-2")))
                .andExpect(jsonPath("$.data[1].links", hasSize(1)))
                .andExpect(jsonPath("$.data[1].links[0].rel", is("self")))
                .andExpect(jsonPath("$.data[1].links[0].href", endsWith("/api/appsettings/feature-2")));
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

    @Test
    void shouldReturnAppSettingByName() throws Exception {
        // Arrange
        AppSetting setting = new Feature1(true);
        when(appSettingManager.get("feature-1")).thenReturn(setting);

        // Act & Assert
        mockMvc.perform(get("/api/appsettings/feature-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("feature-1")))
                .andExpect(jsonPath("$.data.description", is("First feature")))
                .andExpect(jsonPath("$.data.configuration.enabled", is(true)));
    }

    @Test
    void shouldReturn404WhenAppSettingNotFoundByName() throws Exception {
        // Arrange
        when(appSettingManager.get("NonExistent"))
                .thenThrow(new MissingAppSettingException("NonExistent"));

        // Act & Assert
        mockMvc.perform(get("/api/appsettings/NonExistent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title", is("App setting not found")))
                .andExpect(jsonPath("$.detail", containsString("NonExistent")));
    }

    @SettingType("feature-1")
    record Feature1(boolean enabled) implements AppSetting {
        @Override
        public String getDescription() {
            return "First feature";
        }
    }

    @SettingType("feature-2")
    record Feature2(boolean enabled) implements AppSetting {
        @Override
        public String getDescription() {
            return "Second feature";
        }
    }
}