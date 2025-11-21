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

    @Autowired
    private AppSettingRepository repository;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldSaveAndRetrieveAppSetting() {
        // Given
        TestParameters params = new TestParameters("test-name", 42);
        AppSetting setting = new TestAppSetting(params, true, "Test description");

        // When
        settingsStore.save(setting);

        // Then
        Optional<AppSetting> retrieved = settingsStore.find(TestAppSetting.class.getSimpleName());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getName()).isEqualTo(TestAppSetting.class.getSimpleName());
        assertThat(retrieved.get().getDescription()).isEqualTo("Test description");
        assertThat(retrieved.get().isEnabled()).isTrue();

        TestParameters retrievedParams = retrieved.get().getParameters();
        assertThat(retrievedParams.getName()).isEqualTo("test-name");
        assertThat(retrievedParams.getValue()).isEqualTo(42);
    }

    @Test
    void shouldUpdateExistingAppSetting() {
        // Given - save initial setting
        TestParameters params1 = new TestParameters("initial", 10);
        AppSetting setting1 = new TestAppSetting(params1, true, "Initial");
        settingsStore.save(setting1);

        // When - update with new values
        TestParameters params2 = new TestParameters("updated", 20);
        AppSetting setting2 = new TestAppSetting(params2, false, "Updated");
        settingsStore.save(setting2);

        // Then
        Optional<AppSetting> retrieved = settingsStore.find("TestAppSetting");
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getDescription()).isEqualTo("Updated");
        assertThat(retrieved.get().isEnabled()).isFalse();

        TestParameters retrievedParams = retrieved.get().getParameters();
        assertThat(retrievedParams.getName()).isEqualTo("updated");
        assertThat(retrievedParams.getValue()).isEqualTo(20);
    }

    @Test
    void shouldDeleteAppSetting() {
        // Given
        TestParameters params = new TestParameters("to-delete", 99);
        AppSetting setting = new TestAppSetting(params, true, "Will be deleted");
        settingsStore.save(setting);

        // Verify it exists
        assertThat(settingsStore.find(setting.getName())).isPresent();

        // When
        settingsStore.delete(setting);

        // Then
        assertThat(settingsStore.find("Test")).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenSettingNotFound() {
        // When
        Optional<AppSetting> retrieved = settingsStore.find("NonExistent");

        // Then
        assertThat(retrieved).isEmpty();
    }

    @Test
    void shouldPersistToPostgresDatabase() {
        // Given
        TestParameters params = new TestParameters("postgres-test", 123);
        AppSetting setting = new TestAppSetting(params, true, "Stored in Postgres");

        // When
        settingsStore.save(setting);

        // Then - verify directly in repository
        Optional<AppSettingEntity> entity = repository.findById("TestAppSetting");
        assertThat(entity).isPresent();
        assertThat(entity.get().getName()).isEqualTo(TestAppSetting.class.getSimpleName());
        assertThat(entity.get().isEnabled()).isTrue();
        assertThat(entity.get().getDescription()).isEqualTo("Stored in Postgres");

        // Verify parameters are stored as JSON
        assertThat(entity.get().getParameters()).isNotNull();
        assertThat(entity.get().getParameters()).isInstanceOf(TestParameters.class);
    }

    @Test
    void shouldHandleNullDescription() {
        // Given
        TestParameters params = new TestParameters("no-desc", 5);
        AppSetting setting = new TestAppSetting(params, true, null);

        // When
        settingsStore.save(setting);

        // Then
        Optional<AppSetting> retrieved = settingsStore.find("TestAppSetting");
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getDescription()).isNull();
    }
}
