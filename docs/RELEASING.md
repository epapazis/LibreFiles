# Releasing

You generate and keep the release signing key. The repository never contains it, and the project cannot recover it.
**If you lose the key, you can no longer publish updates that install over existing copies.**

## 1. Create the key (once, on your own computer)

```bash
keytool -genkeypair -v -keystore librefiles-release.jks -alias librefiles \
  -keyalg RSA -keysize 4096 -validity 10000
```

Choose strong passwords. Make at least two offline backups of `librefiles-release.jks` (for example an encrypted USB stick) and keep the passwords in a password manager.
Never commit the file. `.gitignore` already excludes `*.jks` and `*.keystore`.

## 2. Add four repository secrets

GitHub: **Settings → Secrets and variables → Actions → New repository secret**

| Secret | Value |
| --- | --- |
| `LIBREFILES_KEYSTORE_BASE64` | `base64 -w0 librefiles-release.jks` (on macOS: `base64 -i librefiles-release.jks`) |
| `LIBREFILES_KEYSTORE_PASSWORD` | the keystore password |
| `LIBREFILES_KEY_ALIAS` | `librefiles` |
| `LIBREFILES_KEY_PASSWORD` | the key password |

## 3. Tag and push

Update `versionCode` and `versionName` in `app/build.gradle.kts` and `CHANGELOG.md`, commit, then:

```bash
git tag v0.1.0 && git push origin v0.1.0
```

The `Release` workflow tests, builds the signed APK, runs the privacy gate, writes `SHA256SUMS.txt`, and creates a GitHub release.
It refuses to publish if the secrets are missing.

## 4. Check what was published

```bash
sha256sum -c SHA256SUMS.txt
apksigner verify --print-certs LibreFiles-v0.1.0.apk     # from the Android SDK build-tools
```

Keep the certificate fingerprint printed by the second command in the release notes, so users can confirm future releases come from the same key.

## Not done yet

Reproducible-build verification and the Gradle distribution checksum (see DEPENDENCIES.md) are open items.
