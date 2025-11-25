# Simple library app settings library

This is an unambitious library for working with and storing app(lication) settings.
An app setting has a name (identifier), is either on or off, and may have parameters – and that's it.
There's nothing more to it, and there really shouldn't be.

There are three libraries in this repo:
- [core library](#simple-appsettings-core-library)
- [spring JPA library](#simple-appsettings-spring-jpa-library)
- [spring controller library](#simple-appsettings-spring-controller-library)

## Simple appsettings core library

The core library provides the basic functionality for working with app settings. This library is agnostic to the
underlying storage mechanism and framework.

The primary entry point to working with app settings is the `AppSettingManager` class, which handle the lifecycle of
the app settings.

The abstract `AbstractAppSetting` class provide the base functionality for app settings. Any app setting must extend this class.
Each app setting must take a `parameter` object - which may be a `NullParameter` if the app setting doesn't require any
parameters.

```java
// Example App Setting
public class MyAppSetting extends AbstractAppSetting {
    public TestAppSetting(MyParameters parameters, boolean enabled, String description) {
        super(parameters, enabled, description);
    }
}

// Example usage
var manager = new AppSettingManager(store); // store is an implementation of SettingsStore
AppSetting setting = manager.get(MyAppSetting.class);
MyParameters = setting.getParameters();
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
    description TEXT,
    enabled BOOLEAN NOT NULL,
    type TEXT NOT NULL,
    parameters JSONB
);
```

`type` is the fully qualified java class name of the app setting.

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
- GET `/appsettings/{appsettingName}` - returns a single app setting
- PATCH `/appsettings/{appsettingName}/enable` - updates an app setting
- PATCH `/appsettings/{appsettingName}/disable` - updates an app setting

## Misc

### Deploy to maven central
You need gpg keys set up. If you don't have `gpg` installed, run `brew install gpg` (on MacOS).
Then generate a key pair with `gpg --gen-key`.

You find the gpp identifier by running `gpg --list-keys --keyid-format LONG`. The key will start with
`pub ed25519/KEY_HERE`.  
Add this key to the reactor pox.xml `gpg.keyname` properties.

Then, go to your `settings.xm` and add a server:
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
