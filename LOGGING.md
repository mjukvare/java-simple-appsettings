# Logging Configuration

The simple-appsettings library uses SLF4J for logging, allowing you to control log output through your application's logging framework (Logback, Log4j2, etc.).

## Log Levels

The library logs at different levels:

- **TRACE**: Very detailed information (field-level operations, reflection details)
- **DEBUG**: Detailed flow information (method calls, lookups, database operations)
- **INFO**: High-level operations (save, enable, disable, delete)
- **WARN**: Potential issues (duplicate saves, missing settings)
- **ERROR**: Errors (currently handled via exceptions)

## Default Behavior

By default, most applications have logging set to **INFO** level, so you'll only see important operations like:
- App settings saved
- App settings enabled/disabled
- App settings deleted

## Enabling Debug/Trace Logs

### Spring Boot (Logback)

Add to your `application.yml` or `application.properties`:

**application.yml:**
```yaml
logging:
  level:
    com.mjukvare.simpleappsettings: DEBUG  # or TRACE for even more detail
```

**application.properties:**
```properties
logging.level.com.mjukvare.simpleappsettings=DEBUG
```

### Fine-grained Control

You can control logging per module:

```yaml
logging:
  level:
    # Core library logging
    com.mjukvare.simpleappsettings.core: INFO

    # JPA persistence logging
    com.mjukvare.simpleappsettings.springjpa: DEBUG

    # Controller logging
    com.mjukvare.simpleappsettings.springcontroller: INFO
```

### Specific Class Logging

```yaml
logging:
  level:
    # Only log AppSettingsManager operations
    com.mjukvare.simpleappsettings.core.DefaultAppSettingManager: DEBUG

    # Only log JPA database operations
    com.mjukvare.simpleappsettings.springjpa.JpaSettingsStore: TRACE
```

## Example Log Output

### INFO Level (default):
```
2025-11-21 08:30:15.123  INFO --- AppSettingsManager : Saved app setting: EmailNotification (enabled: true)
2025-11-21 08:30:20.456  INFO --- AppSettingsManager : Enabled app setting: FeatureFlag
```

### DEBUG Level:
```
2025-11-21 08:30:15.120  DEBUG --- AppSettingsManager : Attempting to save app setting: EmailNotificationAppSetting
2025-11-21 08:30:15.121  DEBUG --- JpaSettingsStore   : Saving app setting to database: EmailNotification
2025-11-21 08:30:15.123  INFO  --- AppSettingsManager : Saved app setting: EmailNotification (enabled: true)
```

### TRACE Level:
```
2025-11-21 08:30:15.119  TRACE --- AppSettingsManager : Trimmed 'AppSetting' suffix from name: EmailNotificationAppSetting -> EmailNotification
2025-11-21 08:30:15.121  TRACE --- JpaSettingsStore   : Persisted app setting entity: EmailNotification
2025-11-21 08:30:15.122  TRACE --- AppSettingsManager : Found app setting: EmailNotification
```

## Disabling All Library Logging

```yaml
logging:
  level:
    com.mjukvare.simpleappsettings: OFF
```

## Production Recommendations

For production environments, we recommend:

```yaml
logging:
  level:
    # Default to INFO for visibility of important operations
    com.mjukvare.simpleappsettings: INFO

    # Only enable DEBUG/TRACE when troubleshooting issues
```

This provides visibility into what the library is doing without overwhelming your logs with technical details.
