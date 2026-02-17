package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.springjpa.config.AppSettingsJpaAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for JpaSettingsStore using a real PostgreSQL database via Testcontainers.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ComponentScan(basePackages = "com.mjukvare.simpleappsettings.springjpa")
@Import(AppSettingsJpaAutoConfiguration.class)
class JpaSettingsStoreIntegrationTest {

    @Autowired
    private JpaSettingsStore sut;

    @Test
    void shouldSaveAndRetrieveAppSetting() {
        var setting = new TestAppSetting("test-name", 42);

        sut.save(setting);

        Optional<TestAppSetting> retrieved = sut.find("test-setting", TestAppSetting.class);
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getName()).isEqualTo("test-setting");
        assertThat(retrieved.get().getDescription()).isEqualTo("Test app setting for integration tests");
        assertThat(retrieved.get().name()).isEqualTo("test-name");
        assertThat(retrieved.get().value()).isEqualTo(42);
    }

    @Test
    void shouldUpdateExistingAppSetting() {
        var setting1 = new TestAppSetting("initial", 10);
        sut.save(setting1);

        var setting2 = new TestAppSetting("updated", 20);

        sut.save(setting2);

        Optional<TestAppSetting> retrieved = sut.find("test-setting", TestAppSetting.class);
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().name()).isEqualTo("updated");
        assertThat(retrieved.get().value()).isEqualTo(20);
    }

    @Test
    void shouldDeleteAppSetting() {
        var setting = new TestAppSetting("to-delete", 99);
        sut.save(setting);

        sut.delete(setting);

        assertThat(sut.find("test-setting", TestAppSetting.class)).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenSettingNotFound() {
        Optional<TestAppSetting> retrieved = sut.find("NonExistent", TestAppSetting.class);

        assertThat(retrieved).isEmpty();
    }

    @Test
    void shouldListAllSettings() {
        var setting = new TestAppSetting("list-test", 100);
        sut.save(setting);

        var all = sut.listAll();

        assertThat(all).isNotEmpty()
                .anyMatch(info -> info.name().equals("test-setting"))
                .allMatch(Objects::nonNull);
    }

    @Test
    void shouldCheckExistence() {
        var setting = new TestAppSetting("exists-test", 42);
        sut.save(setting);

        assertThat(sut.exists("test-setting")).isTrue();
        assertThat(sut.exists("non-existent")).isFalse();
    }
}