package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSetting;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for JpaSettingsStore using a real PostgreSQL database via Testcontainers.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(classes = TestConfig.class)
@ComponentScan(basePackages = "com.mjukvare.simpleappsettings.springjpa")
class JpaSettingsStoreIntegrationTest implements PostgresContainer {

    @Autowired
    private JpaSettingsStore settingsStore;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldSaveAndRetrieveAppSetting() {
        // Arrange
        var setting = new TestAppSetting("test-name", 42);

        // Act
        settingsStore.save(setting);

        // Assert
        Optional<AppSetting> retrieved = settingsStore.find("test-setting");
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getName()).isEqualTo("test-setting");
        assertThat(retrieved.get().getDescription()).isEqualTo("Test app setting for integration tests");

        TestAppSetting retrievedSetting = (TestAppSetting) retrieved.get();
        assertThat(retrievedSetting.name()).isEqualTo("test-name");
        assertThat(retrievedSetting.value()).isEqualTo(42);
    }

    @Test
    void shouldUpdateExistingAppSetting() {
        // Arrange
        var setting1 = new TestAppSetting("initial", 10);
        settingsStore.save(setting1);

        var setting2 = new TestAppSetting("updated", 20);

        // Act
        settingsStore.save(setting2);

        // Assert
        Optional<AppSetting> retrieved = settingsStore.find("test-setting");
        assertThat(retrieved).isPresent();

        TestAppSetting retrievedSetting = (TestAppSetting) retrieved.get();
        assertThat(retrievedSetting.name()).isEqualTo("updated");
        assertThat(retrievedSetting.value()).isEqualTo(20);
    }

    @Test
    void shouldDeleteAppSetting() {
        // Arrange
        var setting = new TestAppSetting("to-delete", 99);
        settingsStore.save(setting);

        // Act
        settingsStore.delete(setting);

        // Assert
        assertThat(settingsStore.find("test-setting")).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenSettingNotFound() {
        // Act
        Optional<AppSetting> retrieved = settingsStore.find("NonExistent");

        // Assert
        assertThat(retrieved).isEmpty();
    }

    @Test
    void shouldFindAllSettings() {
        // Arrange
        var setting = new TestAppSetting("list-test", 100);
        settingsStore.save(setting);

        // Act
        var all = settingsStore.findAll();

        // Assert
        assertThat(all).isNotEmpty();
        assertThat(all).anyMatch(s -> s.getName().equals("test-setting"));
    }
}