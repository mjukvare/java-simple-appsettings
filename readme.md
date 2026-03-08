# Simple library app settings library

This is an unambitious and opinionated library for working with and storing app(lication) settings.
An app setting has a name (identifier) and may carry some fields, and that's it. Feature flag is either on or off.
There's nothing more to it, and there really shouldn't be.

There are four libraries in this repo:
- [core library](#simple-appsettings-core-library)
- [spring JPA library](#simple-appsettings-spring-jpa-library)
- [spring controller library](#simple-appsettings-spring-controller-library)
- [spring enum validation library](#simple-appsettings-spring-enum-validation-library)


## Simple appsettings core library

The core library provides the fundamental types and interfaces for working with app settings. It is agnostic to
the underlying storage mechanism and framework.

### Declaring settings

All settings are declared in a central enum. Each constant is annotated with `@SettingType` pointing to the
concrete `AppSetting` record that holds its data:

```java
public enum Settings {
    @SettingType(FeatureFlag.class)
    DARK_MODE,

    @SettingType(RateLimit.class)
    RATE_LIMIT
}
```

The enum constant name (e.g. `DARK_MODE`) is used as the key in the backing store.

### Defining a setting type

An `AppSetting` is a plain Java record implementing the `AppSetting` marker interface:

```java
public record RateLimit(int requestsPerMinute) implements AppSetting {}
```

For simple on/off switches, use the built-in `FeatureFlag` type rather than defining your own.

### AppSettingManager

`AppSettingManager` is the primary API for managing the lifecycle of settings:

```java
// Save a new setting (throws if it already exists)
manager.save(Settings.RATE_LIMIT, new RateLimit(100));

// Update an existing setting
manager.update(Settings.RATE_LIMIT, new RateLimit(200));

// Retrieve a setting
RateLimit limit = manager.get(Settings.RATE_LIMIT);

// Delete a setting
manager.delete(Settings.RATE_LIMIT);

// List all persisted settings
List<AppSettingInfo> all = manager.list();
```

### Feature flags

`FeatureFlag` is a built-in setting type representing a simple on/off switch:

```java
// Save initially disabled
manager.save(Settings.DARK_MODE, new FeatureFlag(false));

// Toggle on or off
manager.toggle(Settings.DARK_MODE, true);

// Check state — returns false if not yet saved
if (manager.enabled(Settings.DARK_MODE)) {
    // feature is active
}
```

### Events

`AppSettingEvents` allows reacting to setting lifecycle changes. Handlers can be registered globally
(all settings) or scoped to a specific enum key:

```java
AppSettingEvents events = new AppSettingEvents()
    .onCreated(ctx -> log.info("Created: {}", ctx.name()))
    .onUpdated(ctx -> log.info("Updated: {}", ctx.name()))
    .onFeatureEnabled(Settings.DARK_MODE, flag -> applyTheme())
    .onFeatureDisabled(Settings.DARK_MODE, flag -> resetTheme());

manager.setEvents(events);
```

## Simple appsettings spring JPA library

This library provides a simple JPA implementation of the app settings library. This library also autoconfigures the
`AppSettingManager` bean with a JPA backed repository for storage.

## Database table

The table name is configurable through spring configuration. The default table name is `appsettings`.

```yaml
simple-appsettings:
  jpa:
    table-name: appsettings # this is the default name
```

And the expected table structure is:

```postgresql
CREATE TABLE appsettings (
    name TEXT PRIMARY KEY,
    data JSONB
);
```

## Simple appsettings spring controller library

This library provides a simple controller for retrieving and disabling/enabling app settings.

### Controller endpoints

By default, the endpoints are available at `/api/appsettings`. This path is configurable through spring configuration.

```yaml
simple-appsettings:
  controller:
    base-path: /api/customsettings
```

The controller provides the following endpoints:
- GET `/appsettings` - returns all app settings
- POST `/appsettings/feature/toggle` - toggles a feature. Takes a request body with feature and enable state.

## Simple appsettings spring enum validation library

This library validates that your settings enum is correctly configured at application startup.
Add the dependency and annotate your main application class:

```java
@SpringBootApplication
@EnableAppSettingEnumValidation(Settings.class) // <- Add this
public class MyApplication { ... }
```

After all beans are initialized, the validator checks every enum constant and logs a warning if:
- A constant is missing `@SettingType` (it will be silently ignored by the library)
- A constant's setting has not yet been saved to the store

The application always starts regardless of warnings. This library requires no knowledge of which
`SettingsStore` implementation is in use — it works with any backend.

## Misc

### Deploy to maven central
You need gpg keys set up. If you don't have `gpg` installed, run `brew install gpg` (on MacOS).
Then generate a key pair with `gpg --gen-key`.

You find the gpp identifier by running `gpg --list-keys --keyid-format LONG`. The key will start with
`pub ed25519/KEY_HERE`.  
Add this key your `~/.m2/setting.xml` in a profile with a `gpg.keyname` property.

Then, add a server:
```xml
<server>
    <id>gpg.passphrase</id>
    <passphrase>GPP_PASSWORD</passphrase>
</server>
```

The GPG_PASSWORD is the passphrase you set when generating the key. Entering the encrypted version of the password in
`<passphrase>`. First, create an encrypted master password using `mvn --encrypt-master-password YOUR_PASSWORD` and store it in your
`~/.m2/settings-security.xml`.

```xml
<!-- Contents of ~/.m2/settings-security.xml -->
<settingsSecurity>
  <master>{YOUR_ENCRYPTED_MASTER}</master>
</settingsSecurity>
```

This master password is used whenever you encrypt anything else. Now you can encrypt the gpg password using
`mvn --encrypt-password YOUR_PASSWORD`, and store it in `~/.m2/settings.xml`.


Run `mvn deploy`.
