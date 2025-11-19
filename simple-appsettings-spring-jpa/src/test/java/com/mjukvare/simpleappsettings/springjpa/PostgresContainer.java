package com.mjukvare.simpleappsettings.springjpa;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Test interface that provides a PostgreSQL container for integration tests.
 * Classes implementing this interface will automatically get a PostgreSQL database
 * configured for their tests.
 */
@Testcontainers
public interface PostgresContainer {

    String POSTGRES_IMAGE = "postgres:16-alpine";

    @Container
    @SuppressWarnings("resource")
    PostgreSQLContainer<?> container = new PostgreSQLContainer<>(POSTGRES_IMAGE)
            .withDatabaseName("appsettings_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
        registry.add("spring.datasource.hikari.max-lifetime", () -> 60000);
        registry.add("spring.datasource.hikari.keepalive-time", () -> 30000);
        registry.add("spring.jpa.properties.hibernate.show_sql", () -> true);
        registry.add("spring.jpa.properties.hibernate.format_sql", () -> true);
        registry.add("spring.jpa.show-sql", () -> true);
        registry.add("logging.level.org.hibernate.type", () -> "TRACE");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }
}
