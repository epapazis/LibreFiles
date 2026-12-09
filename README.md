# LibreFiles

An open-source Android file manager that aims to combine strong local search, real security and full
customisation, with no advertisements, analytics, telemetry or tracking.

> **Your files. Your device. Your privacy. Your design.**

**Status: Phase 1 of 11 (project foundation).** LibreFiles is an early build. It is not a file manager yet.

## What this build does

- Shows the capacity of your internal storage and any mounted SD card or USB volume that Android lists.
- Lets you choose a light, dark, pure-black (AMOLED) or system theme, and wallpaper colours on Android 12+.
- Requests **no permissions**: no internet, no storage access.

## What it does not do yet

File browsing, file operations, search, the master password, biometrics, the encrypted vault and credential
manager, archives, viewers, network storage, the storage analyzer and the theme/dashboard editors are all
**not implemented**. Nothing in this build is protected by a password. The app says so on its home screen.
See [docs/ROADMAP.md](docs/ROADMAP.md) for the plan.

## What has actually been verified

| Check | State |
| --- | --- |
| `core:common` logic (size formatting, storage maths, theme settings, WCAG contrast of every colour pair) | Compiled and **16 unit tests passed** with the Kotlin compiler on the author's machine |
| Android modules (`app`, `core:design-system`, `core:storage`, `feature:*`) | **Never compiled.** The authoring environment could not reach Google's Android repositories. They were syntax-checked and reviewed by reading only |
| Gradle build, lint, APK | **Not run.** Your first CI run is the first real build and may need small fixes |
| Privacy gate (`scripts/privacy-check.sh`) | Script tested on sample inputs; it has not yet run against a real APK |
| Security or privacy audit | **None.** No independent audit exists |

## Build it

Requirements: JDK 17 or newer, and the Android SDK (platform **37.1**; Android Studio installs it).

```bash
./gradlew test lintDebug assembleDebug      # APK: app/build/outputs/apk/debug/
```

The wrapper downloads Gradle 9.6.0 on first use. Compose 1.13 requires `compileSdk` 37.1, a new
"minor SDK" release, so use a current Android Studio.

### On GitHub

1. Create an empty repository and push this folder to it (`git init`, `git add .`, `git commit`, `git push`).
2. Open the **Actions** tab. The `CI` workflow runs tests, lint, builds the APKs and runs the privacy gate.
3. Download the debug APK from the finished run's **Artifacts**.
4. To publish a signed release, follow [docs/RELEASING.md](docs/RELEASING.md). You create and keep the signing key.

The application id and package names (`org.librefiles.*`) are placeholders. Change them before publishing
if you want an id you control.

## Layout

```
app/                    entry point, navigation, wiring
core/common/            pure Kotlin logic (no Android): tested on any JVM
core/design-system/     Material 3 theme, shapes, typography, original icons
core/storage/           reads volume capacity through Android APIs
feature/dashboard/      home screen
feature/settings/       appearance settings and privacy facts
docs/                   architecture, search and security designs, risks, dependencies
scripts/                privacy gate used by CI
```

More modules (database, security, crypto, network, archive, further features) are added in the phase that
needs them, not before. See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Privacy

Read [PRIVACY.md](PRIVACY.md). The short version: no ads, no analytics, no telemetry, no tracking, no network
permission in this build, and a CI gate that fails if that changes.

## Contributing, security, licence

[CONTRIBUTING.md](CONTRIBUTING.md) · [SECURITY.md](SECURITY.md) · [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) ·
licensed under the [Apache License 2.0](LICENSE).
