package com.mjukvare.simpleappsettings.springjpa;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjukvare.simpleappsettings.springjpa.AppSettingRepository;
import com.mjukvare.simpleappsettings.springjpa.JpaSettingsStore;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Test configuration for JPA integration tests.
 */
@SpringBootApplication
public class TestConfig {

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public JpaSettingsStore jpaSettingsStore(AppSettingRepository repository) {
        return new JpaSettingsStore(repository);
    }
}
