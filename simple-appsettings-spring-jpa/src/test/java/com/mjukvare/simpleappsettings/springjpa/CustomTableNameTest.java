package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.springjpa.config.AppSettingsJpaAutoConfiguration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class CustomTableNameTest implements PostgresContainer {

    @Nested
    @DataJpaTest
    @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
    @Import({TestConfig.class, AppSettingsJpaAutoConfiguration.class})
    @TestPropertySource(properties = {
            "simple-appsettings.jpa.table-name=custom_table"
    })
    class WithCustomTableName {

        @Autowired
        private JpaSettingsStore settingsStore;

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
    @Import({TestConfig.class, AppSettingsJpaAutoConfiguration.class})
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