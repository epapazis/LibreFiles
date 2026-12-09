# Privacy audit log

A record of release privacy checks. Entries state exactly what was run. No third-party audit has been done.

## Phase 1 (0.1.0, unreleased): source-level review, 9 Dec 2026

Method: reading and searching the repository's source files. The app was **not built**, so the compiled manifest and the resolved dependency tree were **not** inspected.

| Check | Result |
| --- | --- |
| `uses-permission` elements in `app/src/main/AndroidManifest.xml` | 0 |
| Logging calls (`Log.*`, `println`, Timber) in Kotlin sources | 0 |
| Network APIs (`java.net`, `HttpURLConnection`, OkHttp, Retrofit, Ktor, `WebView`, sockets) in Kotlin sources | 0 |
| Advertising / analytics / telemetry library names in sources and the version catalog | 0 (the only text match is the settings string "No ads, analytics or telemetry") |
| Hard-coded passwords or keys in sources and build files | 0 |
| `allowBackup` | `false` |
| Credentials stored | none; the app has no credential feature yet |
| Library dependencies | AndroidX (Compose, Activity, Lifecycle, Navigation, DataStore, Core) and kotlinx-coroutines |

**Not yet checked:** the merged manifest of a real build (libraries can add permissions or components), the transitive dependency tree, runtime network behaviour.
Both build-time checks are automated by `scripts/privacy-check.sh` in CI; the first real results will be recorded here.

## Template for future entries

Release version, date, who ran it, commands run, the full permission list from the APK (`aapt2 dump permissions`), the dependency scan output, runtime network observation (if done), findings, and fixes.
