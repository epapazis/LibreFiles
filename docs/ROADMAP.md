# Roadmap and status

"Done" means: compiled in CI, tests written and passing, and nothing claimed that was not run.
Status below is what is true today.

| Phase | Scope | Status |
| --- | --- | --- |
| 1. Foundation | Gradle project, Material 3 theme, navigation, dashboard (real storage cards), settings, icons, CI | **Written.** Core logic tested (16 tests). Android modules not yet compiled by anyone |
| 2. Security foundation | Master password, Argon2id, key hierarchy, app lock, biometrics, credential encryption | Designed in [SECURITY_DESIGN.md](SECURITY_DESIGN.md). Not started |
| 3. Core file manager | Browsing (File + SAF + MediaStore), operations with journal and staging, selection, sorting, favourites, recents, dual pane | Not started |
| 4. Search engine | Encrypted index, FTS5, query language, natural language, duplicates, indexing control centre | Designed in [SEARCH_DESIGN.md](SEARCH_DESIGN.md). Not started |
| 5. Storage management | Analyzer, large files, empty folders, trash | Not started |
| 6. Archives and viewers | ZIP, 7z, TAR family, RAR (licence review first), media/document/code viewers | Not started |
| 7. Vault and credentials | Encrypted vault, credential manager, recovery key, backup and restore | Not started |
| 8. Network | SMB, SFTP, WebDAV, FTP(S), local Wi-Fi sharing; isolated optional modules | Not started |
| 9. Power user | Root explorer, batch rename, comparison, terminal integration | Not started |
| 10. Personalisation | Theme editor, dashboard editor, icon styles, typography, navigation and animation settings | Not started (Phase 1 has the theme foundation only) |
| 11. Release quality | Audit, performance, accessibility, signing, release notes | Not started |

Each phase ends with: build, tests, a list of what changed, and an update to this table and to `CHANGELOG.md`.
The order is the author's suggestion from the specification. Phase 2 comes before file operations so that
the app lock exists before there is anything worth protecting.
