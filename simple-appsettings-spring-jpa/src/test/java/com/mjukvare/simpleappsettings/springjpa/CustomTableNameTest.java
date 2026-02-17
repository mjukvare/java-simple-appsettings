package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.SettingsStore;
import com.mjukvare.simpleappsettings.springjpa.config.AppSettingsJpaAutoConfiguration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CustomTableNameTest {

    @Nested
    @DataJpaTest
    @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
    @Import(AppSettingsJpaAutoConfiguration.class)
    @TestPropertySource(properties = {
            "simple-appsettings.jpa.table-name=custom_table"
    })
    class WithCustomTableName {

        @Autowired
        private SettingsStore settingsStore;

        @Autowired
        private TestEntityManager entityManager;

        @Test
        void shouldUseCustomTableName() {
            var setting = new TestAppSetting("test-name", 42);

            assertThatNoException().isThrownBy(() -> settingsStore.save(setting));

            Long count = (Long) entityManager.getEntityManager()
                    .createNativeQuery("SELECT COUNT(*) FROM custom_table")
                    .getSingleResult();
            assertThat(count).isEqualTo(1);
        }
    }

    @Nested
    @DataJpaTest
    @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
    @Import(AppSettingsJpaAutoConfiguration.class)
    class WithDefaultTableName {

        @Autowired
        private JpaSettingsStore settingsStore;

        @Autowired
        private TestEntityManager entityManager;

        @Test
        void shouldUseDefaultTableName() {
            var setting = new TestAppSetting("test-name", 42);

            assertThatNoException().isThrownBy(() -> settingsStore.save(setting));

            Long count = (Long) entityManager.getEntityManager()
                    .createNativeQuery("SELECT COUNT(*) FROM appsettings")
                    .getSingleResult();
            assertThat(count).isEqualTo(1);
        }
    }
}