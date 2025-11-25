package com.mjukvare.simpleappsettings.springcontroller.controllers;

import com.mjukvare.simpleappsettings.core.AbstractAppSetting;
import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.core.AppSettingManager;
import com.mjukvare.simpleappsettings.core.NullParameters;
import com.mjukvare.simpleappsettings.core.exceptions.MissingAppSettingException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppsettingsController.class)
class AppsettingsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppSettingManager appSettingManager;

    @Test
    void shouldReturnListOfAppSettingsWithNameAndEnabled() throws Exception {
        // Arrange
        AppSetting setting1 = new Feature1(true, "First feature");
        AppSetting setting2 = new Feature2(false, "Second feature");
        when(appSettingManager.list()).thenReturn(List.of(setting1, setting2));

        // Act & Assert
        mockMvc.perform(get("/api/appsettings"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].name", is("Feature1")))
                .andExpect(jsonPath("$.data[0].enabled", is(true)))
                .andExpect(jsonPath("$.data[1].name", is("Feature2")))
                .andExpect(jsonPath("$.data[1].enabled", is(false)));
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
        AppSetting setting = new Feature1(true, "Test feature");
        when(appSettingManager.get("Feature1")).thenReturn(setting);

        // Act & Assert
        mockMvc.perform(get("/api/appsettings/Feature1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name", is("Feature1")))
                .andExpect(jsonPath("$.data.description", is("Test feature")))
                .andExpect(jsonPath("$.data.enabled", is(true)))
                .andExpect(jsonPath("$.data.parameters").exists());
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

    @Test
    void shouldEnableAppSetting() throws Exception {
        // Arrange
        AppSetting setting = new Feature1(false, "Test feature");
        when(appSettingManager.get("Feature1")).thenReturn(setting);
        doNothing().when(appSettingManager).enable(any());

        // Act & Assert
        mockMvc.perform(patch("/api/appsettings/Feature1/enable"))
                .andExpect(status().isNoContent());

        verify(appSettingManager).enable(Feature1.class);
    }

    @Test
    void shouldReturn404WhenEnablingNonExistentAppSetting() throws Exception {
        // Arrange
        when(appSettingManager.get("NonExistent"))
                .thenThrow(new MissingAppSettingException("NonExistent"));

        // Act & Assert
        mockMvc.perform(patch("/api/appsettings/NonExistent/enable"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title", is("App setting not found")));
    }

    @Test
    void shouldDisableAppSetting() throws Exception {
        // Arrange
        AppSetting setting = new Feature1(true, "Test feature");
        when(appSettingManager.get("Feature1")).thenReturn(setting);
        doNothing().when(appSettingManager).disable(any());

        // Act & Assert
        mockMvc.perform(patch("/api/appsettings/Feature1/disable"))
                .andExpect(status().isNoContent());

        verify(appSettingManager).disable(Feature1.class);
    }

    @Test
    void shouldReturn404WhenDisablingNonExistentAppSetting() throws Exception {
        // Arrange
        when(appSettingManager.get("NonExistent"))
                .thenThrow(new MissingAppSettingException("NonExistent"));

        // Act & Assert
        mockMvc.perform(patch("/api/appsettings/NonExistent/disable"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title", is("App setting not found")));
    }

    private static class Feature1 extends AbstractAppSetting<NullParameters> {
        public Feature1(boolean enabled, String description) {
            this.setParameters(NullParameters.empty());
            this.setEnabled(enabled);
            this.setDescription(description);
        }
    }

    private static class Feature2 extends AbstractAppSetting<NullParameters> {
        public Feature2(boolean enabled, String description) {
            this.setParameters(NullParameters.empty());
            this.setEnabled(enabled);
            this.setDescription(description);
        }
    }
}
