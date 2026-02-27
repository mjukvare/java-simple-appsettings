package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.springjpa.autoconfig.AppSettingsJpaAutoConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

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
        sut.save("TEST_SETTING", new TestAppSetting(42));

        Optional<TestAppSetting> retrieved = sut.find("TEST_SETTING", TestAppSetting.class);
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().value()).isEqualTo(42);
    }

    @Test
    void shouldUpdateExistingAppSetting() {
        sut.save("TEST_SETTING", new TestAppSetting(10));
        sut.save("TEST_SETTING", new TestAppSetting(20));

        Optional<TestAppSetting> retrieved = sut.find("TEST_SETTING", TestAppSetting.class);
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().value()).isEqualTo(20);
    }

    @Test
    void shouldDeleteAppSetting() {
        sut.save("TEST_SETTING", new TestAppSetting(99));

        sut.delete("TEST_SETTING");

        assertThat(sut.find("TEST_SETTING", TestAppSetting.class)).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenSettingNotFound() {
        Optional<TestAppSetting> retrieved = sut.find("NON_EXISTENT", TestAppSetting.class);

        assertThat(retrieved).isEmpty();
    }

    @Test
    void shouldListAllSettings() {
        sut.save("TEST_SETTING", new TestAppSetting(100));

        var all = sut.listAll();

        assertThat(all).isNotEmpty()
                .anyMatch(info -> info.name().equals("TEST_SETTING"))
                .allMatch(Objects::nonNull);
    }

    @Test
    void shouldCheckExistence() {
        sut.save("TEST_SETTING", new TestAppSetting(42));

        assertThat(sut.exists("TEST_SETTING")).isTrue();
        assertThat(sut.exists("NON_EXISTENT")).isFalse();
    }
}