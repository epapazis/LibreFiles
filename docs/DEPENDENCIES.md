# Dependencies, toolchain and licence review

Policy: every dependency is reviewed for licence (compatible with Apache 2.0), maintenance, security history, network behaviour, tracking behaviour and transitive dependencies *before* it is added, and recorded here.
Versions are pinned in `gradle/libs.versions.toml`.

## Toolchain (what Phase 1 uses)

| Component | Version | Where it came from | Caveat |
| --- | --- | --- | --- |
| Android Gradle Plugin | 9.5.2 | Android Developers release notes for 9.5 (Oct 2026: needs Gradle 9.6.0, JDK 17, build tools 36.0.0, API 37); 9.5.2 also appears in another project's real upgrade | Not resolved against Google's Maven yet |
| Gradle | 9.6.0 | Required by AGP 9.5; release tag confirmed on GitHub | `distributionSha256Sum` is **not** set: the checksum could not be fetched here. Add it from the official Gradle release page |
| Kotlin | 2.4.21 | kotlinlang.org release history (8 Oct 2026); the compiler was downloaded and used to run the `core:common` tests | |
| Compose BOM | 2026.12.00 | Shown in the Android Developers BOM page | Not confirmed in a Maven repository |
| Compose UI / runtime | 1.13.1 | AndroidX release table (2 Dec 2026) | via BOM |
| Material 3 | 1.5.0 | AndroidX release table (stable, 18 Nov 2026) | via BOM |
| compileSdk | 37.1 | Compose 1.13 needing it is reported by a third-party migration article and several projects' upgrade pull requests, **not** by an official page I could read | If the first build disagrees, check Compose release notes |
| targetSdk / minSdk | 37 / 26 | Spec: latest stable API; Android 8.0 | targetSdk 37 behaviour changes are untested |
| activity-compose 1.13.0, lifecycle 2.11.1, navigation-compose 2.10.2, datastore-preferences 1.3.0, core-ktx 1.19.1 | AndroidX release table | latest *stable* rows | |
| kotlinx-coroutines | 1.11.0 | Release tag exists on GitHub | Nothing else checked |
| JUnit | 4.13.2 | Tag exists; used in the local test run | |

GitHub Actions are pinned to commit SHAs read from each project's release tags: `actions/checkout` v7.0.1, `actions/setup-java` v6.3.0, `actions/upload-artifact` v7.0.2.

## Phase 1 runtime dependencies

AndroidX Compose (UI, foundation, Material 3), Activity, Lifecycle, Navigation, DataStore, Core, and kotlinx-coroutines. All Apache-2.0 per their publishers. None contain advertising, analytics or telemetry,
**but the transitive tree has not been inspected yet**; CI scans it on every build (`scripts/privacy-check.sh`).

## Candidates for later phases

"Checked" below means: the licence file in the project's repository was read and the date of its latest commit noted (on 8–9 Dec 2026). It is not a security review.

| Library | Purpose | Licence found | Latest commit | Decision |
| --- | --- | --- | --- | --- |
| BouncyCastle (`bc-java`) | Argon2id; SSH crypto | MIT-style (its `LICENSE.html`) | 6 Dec 2026 | Candidate for Argon2id. Check Android size and the `bcprov` / `bcpkix` split |
| SQLCipher for Android | Encrypted SQLite with its own SQLite build | BSD-style (Zetetic); exact clauses to confirm | 1 Dec 2026 | Candidate for the encrypted index. **FTS5 and `trigram` availability must be tested on a device** |
| Apache Commons Compress | ZIP, TAR, GZIP, BZIP2, 7z (reading, and writing) | Apache-2.0 | 7 Dec 2026 | Candidate. Verify each format and any 7z encryption limits before advertising |
| XZ for Java | XZ / LZMA | 0BSD-style permissive | 29 Oct 2026 | Candidate (needed by Commons Compress for XZ) |
| zip4j | Password-protected ZIP (AES) | Apache-2.0 | 8 Dec 2026 | Candidate |
| smbj | SMB | Apache-2.0 (source header) | 21 Oct 2026 | Candidate (Phase 8) |
| sshj | SFTP | Apache-2.0 | 8 Dec 2026 | Candidate (Phase 8); needs BouncyCastle |
| Apache Commons Net | FTP / FTPS | Apache-2.0 | 30 Nov 2026 | Candidate (Phase 8) |
| libarchive | RAR extraction (and many formats), BSD-style, per-file notices | BSD-style | 6 Dec 2026 | **Preferred route for RAR.** Needs a native build or an Android binding; no binding was verified |
| **junrar** | RAR extraction | **unRAR licence** | 3 Nov 2026 | **Do not bundle.** The unRAR licence is not an open-source licence and restricts uses such as re-creating RAR compression. Needs legal review, so RAR stays optional until resolved |
| sardine-android | WebDAV | Apache-2.0 | **14 Feb 2024** | **Stale.** Prefer a small WebDAV client on OkHttp |
| PdfBox-Android | PDF text extraction | Apache-2.0 | **28 Dec 2023** | **Stale.** Use the platform's `PdfRenderer` for viewing; find a maintained extractor for indexing |

Named in the designs but **not checked at all**: Room, WorkManager, Biometric, Media3, Tink, Coil, OkHttp, a QR-code library. They get the same review before they are added.
