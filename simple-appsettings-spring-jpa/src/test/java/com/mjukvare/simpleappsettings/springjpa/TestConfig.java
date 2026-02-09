package com.mjukvare.simpleappsettings.springjpa;

import com.fasterxml.jackson.databind.ObjectMapper;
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
    public JpaSettingsStore jpaSettingsStore(AppSettingRepository repository, ObjectMapper objectMapper) {
        return new JpaSettingsStore(repository, objectMapper);
    }
}