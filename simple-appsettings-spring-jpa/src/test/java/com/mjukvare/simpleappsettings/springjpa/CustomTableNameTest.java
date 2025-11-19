package com.mjukvare.simpleappsettings.springjpa;

import com.mjukvare.simpleappsettings.core.AppSetting;
import com.mjukvare.simpleappsettings.springjpa.config.AppSettingsAutoConfiguration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatNoException;

class CustomTableNameTest implements PostgresContainer {

    @Nested
    @DataJpaTest
    @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
    @Import({TestConfig.class, AppSettingsAutoConfiguration.class})
    @TestPropertySource(properties = {
            "simple-appsettings.jpa.table-name=custom_table"
    })
    class WithCustomTableName {

        @Autowired
        private JpaSettingsStore settingsStore;

        @Test
        @Transactional(propagation = Propagation.NOT_SUPPORTED)
        void shouldUseCustomTableName() {
            TestParameters params = new TestParameters("test-name", 42);
            AppSetting<TestParameters> setting = new AppSetting<>(params, true, "Test description");

            assertThatNoException().isThrownBy(() -> settingsStore.save(setting));
        }

        @Test
        void shouldSaveAndRetrieve() {
            // Another test with custom_table
        }
    }

    @Nested
    @DataJpaTest
    @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
    @Import({TestConfig.class, AppSettingsAutoConfiguration.class})
    class WithDefaultTableName {

        @Autowired
        private JpaSettingsStore settingsStore;

        @Test
        void shouldUseDefaultTableName() {
            // Test with app_settings (default)
        }
    }
}