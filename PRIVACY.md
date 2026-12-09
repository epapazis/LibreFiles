# Privacy

LibreFiles is built so that your files and information stay on your device. This page separates what is
true of the current build from what the project commits to for future builds.

## The current build (Phase 1)

- **Network:** the app declares no permissions, including no internet permission. It cannot open network connections itself.
- **Advertising, analytics, telemetry, tracking, crash-report uploads:** none. No such library is included, and
  `scripts/privacy-check.sh` fails the build if one appears in the dependency tree.
- **What it reads:** the size and free space of your storage volumes, to draw the storage cards. It does not read your files.
- **What it stores:** your theme choice, in a private file on the device.
- **Backups:** Android cloud backup is switched off for the app (`allowBackup="false"`).
- **Logs:** the app writes none.

## Commitments for later phases

- Core features work offline. Network storage and wireless sharing are optional, isolated in their own
  modules, off until you enable them, and only ever start from your action.
- No file names, file contents, search queries, credentials or device identifiers are sent to the developers.
  The project runs no server that could receive them.
- **Local processing is still processing.** Search indexing reads and stores file names, metadata and, if you enable it,
  text from your documents, on your device. LibreFiles will not describe this as "no data processing".
  The index can contain sensitive names and snippets, so the design encrypts it (see
  [docs/SECURITY_DESIGN.md](docs/SECURITY_DESIGN.md)) and lets you exclude folders, switch content indexing off, and clear it.
- Diagnostic logs stay local unless you choose to export them.

## How to check these claims yourself

1. Read `app/src/main/AndroidManifest.xml`.
2. Build from source and run `scripts/privacy-check.sh` (the CI workflow shows how).
3. Search the dependency tree: `./gradlew :app:dependencies --configuration releaseRuntimeClasspath`.

The results of each release check are recorded in [docs/PRIVACY_AUDIT.md](docs/PRIVACY_AUDIT.md).
No third-party audit has been carried out.
