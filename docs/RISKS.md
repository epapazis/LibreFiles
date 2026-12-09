# Technical risks and platform limits

Identified up front, with what the project does about each. "Unverified" means not yet tested on a real device or build.

## Build and delivery

1. **The Android modules have never been compiled by the author.** The authoring environment could not reach Google's Android or Maven repositories. *Mitigation:* CI is the first compile; expect small fixes. The pure-Kotlin core is tested.
2. **Brand-new tooling combination:** AGP 9 (built-in Kotlin, new DSL), Kotlin 2.4, Compose 1.13 needing a minor SDK (37.1). *Mitigation:* versions are centralised in one catalog; the CI installs SDK 37.1 and warns if it can't.
3. **Distribution policy.** Google Play restricts broad file access ("All files access") to apps whose core purpose needs it, and requires a declaration; F-Droid and GitHub releases have different rules, and F-Droid cares about reproducible builds and non-free dependencies. *Unverified for the current policy text; check before any store submission.*

## Storage

4. **Android has no single file API.** Scoped storage, SAF, MediaStore and `java.io.File` (with All files access) behave differently; some SAF providers can't rename, move, or report metadata reliably. *Mitigation:* a provider layer that reports capabilities (see ARCHITECTURE.md).
5. **`Android/data` and `Android/obb` are restricted** from Android 11, and further from Android 13. LibreFiles will not promise access there, will say so in the UI, and will never try to bypass the restriction.
6. **USB OTG volumes** appear in the Phase 1 storage cards only if Android lists them via app-specific directories; browsing them needs SAF.
7. **No cross-provider atomicity.** Only a same-filesystem rename is atomic. Everything else uses staging, verification and a journal, and is described as such.

## Search

8. **FTS5 / trigram availability** in the platform SQLite is not guaranteed. *Mitigation:* a bundled, maintained SQLite (SQLCipher) and an on-device capability test.
9. **Encrypted index vs background indexing** are in tension (see SECURITY_DESIGN.md, open decision).
10. **Parsing untrusted documents** (PDF, DOCX, EPUB, archives) is a classic attack surface. *Mitigation:* limits, no execution, parsers isolated and optional per type, fuzzing in Phase 4.
11. **Maintained PDF text extraction for Android is unresolved** (the common library is stale).

## Security

12. **Argon2id memory cost on low-end phones** may be limited by available RAM and affect unlock time. Cost is benchmarked at setup and has a floor; very weak devices are a documented limitation.
13. **Biometric key use with device-credential fallback** needs Android 11+; on Android 8–10 the password is the fallback.
14. **Plaintext leaks via viewers, thumbnails, recents and the clipboard** need explicit handling in each viewer; this is easy to get wrong, so Phase 7 includes a byte-search test of app storage after vault use.
15. **Offline attack on a copied database** is limited only by the password and Argon2id cost; the failed-attempt delay does not stop it.

## Licensing

16. **RAR:** the usual Java library is under the unRAR licence (see DEPENDENCIES.md). RAR extraction is optional and blocked until a compatible route (such as libarchive) is verified.

## Scope

17. **The specification lists 27 deliverables.** They are built phase by phase; each phase must build and pass its tests before the next starts. Phase 1 is a foundation, not a file manager.
