package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSettingInfo;
import com.mjukvare.simpleappsettings.springjpa.autoconfig.AppSettingsJpaAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({AppSettingsJpaAutoConfiguration.class, TestConfig.class})
class JpaSettingsStoreIT {

    @Autowired
    private JpaSettingsStore sut;

    @Test
    void shouldSaveAndRetrieveAppSetting() {
        // Arrange
        sut.save("TEST_SETTING", new TestAppSetting(42));

        // Act
        Optional<TestAppSetting> result = sut.find("TEST_SETTING", TestAppSetting.class);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().value()).isEqualTo(42);
    }

    @Test
    void shouldUpdateExistingAppSetting() {
        // Arrange
        sut.save("TEST_SETTING", new TestAppSetting(10));

        // Act
        sut.save("TEST_SETTING", new TestAppSetting(20));

        // Assert
        Optional<TestAppSetting> retrieved = sut.find("TEST_SETTING", TestAppSetting.class);
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().value()).isEqualTo(20);
    }

    @Test
    void shouldDeleteAppSetting() {
        // Arrange
        sut.save("TEST_SETTING", new TestAppSetting(99));

        // Act
        sut.delete("TEST_SETTING");

        // Assert
        assertThat(sut.find("TEST_SETTING", TestAppSetting.class)).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenSettingNotFound() {
        // Act
        Optional<TestAppSetting> retrieved = sut.find("NON_EXISTENT", TestAppSetting.class);

        // Assert
        assertThat(retrieved).isEmpty();
    }

    @Test
    void shouldListAllSettings() {
        // Arrange
        sut.save("TEST_SETTING", new TestAppSetting(100));

        // Act
        List<AppSettingInfo> all = sut.listAll();

        // Assert
        assertThat(all).isNotEmpty()
                .anyMatch(info -> info.name().equals("TEST_SETTING"))
                .allMatch(Objects::nonNull);
    }

    @Test
    void shouldCheckExistence() {
        // Arrange & Act
        sut.save("TEST_SETTING", new TestAppSetting(42));

        // Assert
        assertThat(sut.exists("TEST_SETTING")).isTrue();
        assertThat(sut.exists("NON_EXISTENT")).isFalse();
    }
}