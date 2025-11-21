# Simple library app settings library

This is an unambitious library for working with and storing app(lication) settings.
An app setting has a name (identifier), is either on or off, and may have parameters – and that's it.
There's nothing more to it, and there really shouldn't be.

## Deploy to maven central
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
