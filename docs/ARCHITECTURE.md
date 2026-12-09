# Architecture

## Principles

- **Modular Clean Architecture, without ceremony.** A module exists only when it has a reason (independent testing,
  a dependency boundary, or an optional feature). Phase 1 has six; the rest of the suggested layout is added when its phase starts.
- **Android-free logic lives in plain Kotlin modules** (`core:common`) so it is tested on any JVM in seconds.
- **Dependencies point inwards.** Features depend on `core:*`; `core:*` never depends on features; `app` wires everything.
- **No hidden network.** Network code will live in its own modules, so the permission and its libraries are visible in one place.

## Modules (Phase 1)

```
app ───────────────► feature:dashboard ──► core:design-system ──► core:common
 │  └──────────────► feature:settings  ──► core:design-system
 └──► core:storage ──► core:common
```

| Module | Type | Responsibility |
| --- | --- | --- |
| `core:common` | Kotlin/JVM | `ByteSize`, `StorageVolumeInfo` + `StorageRepository` interface, `AppearanceSettings`, colour `Palette`, WCAG `Contrast` |
| `core:design-system` | Android library | `LibreFilesTheme`, shapes, typography, `LibreIcon` set |
| `core:storage` | Android library | `AndroidStorageRepository`: capacity of mounted volumes via `getExternalFilesDirs` + `StatFs` (no permission) |
| `feature:dashboard` | Android library | Home screen and its ViewModel |
| `feature:settings` | Android library | Settings screen, ViewModel, DataStore-backed `AppearanceRepository` |
| `app` | Application | Activity, navigation, `AppContainer` |

Screens are stateless composables that take state and callbacks; ViewModels expose `StateFlow`. Settings are stored in
a private Preferences DataStore. The theme is not applied until saved settings are read, so the wrong theme never flashes.

## Decisions

- **Hand-written dependency wiring (`AppContainer`), not Hilt.** Hilt needs a code generator (KSP or kapt), and AGP 9's
  built-in Kotlin changes how those plug in. That is a risk to the first build that Phase 1 does not need. Revisit when the object graph grows.
- **`core:common` holds Android-free colour values** (`Palette`) so contrast can be unit tested; the design system turns them into Compose colours.
- **Original icons** are vectors in `core:design-system`, avoiding an icon-library dependency.
- **`allowBackup=false`** so Google's cloud backup never receives app data. In-app backup/restore arrives in Phase 7.

## Planned: file-system layer (Phase 3)

Android does not give one uniform file API, so the engine talks to a `FileSystem` interface with one implementation per access mechanism:

| Provider | Used for | Notes |
| --- | --- | --- |
| `LocalFileSystem` (`java.io.File`) | Shared storage when "All files access" is granted | Fast; real rename; symlinks need care |
| `SafFileSystem` (`DocumentsContract`) | Folders the user picked, SD cards, USB, document providers | Rename/move/metadata support varies per provider; **capabilities are queried, never assumed** |
| `MediaStoreFileSystem` | Category views (images, video, audio, downloads) | Read-mostly without broad access |
| Remote (SMB/SFTP/WebDAV/FTP) | Phase 8 | Own modules |

Each provider reports what it can do (`canRename`, `canMoveWithinProvider`, `supportsRandomAccess`, `canDeletePermanently`) and the UI
explains limits instead of hiding them.

**Copy/move algorithm.** Write to `name.librefiles-part` in the destination folder, flush, verify size (and a hash when the user enables verification),
then rename into place; for a move, delete the source only after verification. Existing targets go through conflict resolution; nothing is overwritten silently.
Every step is written to an operation journal so an interrupted transfer can be resumed or cleaned up on next start.
Atomicity is claimed only where the provider guarantees it (same-filesystem rename), never across providers.

## Planned: database (Phase 4)

One rebuildable **index** database and one **user-data** database, kept separate on purpose: "Clear index" must never delete favourites, tags or trash records.

User data is keyed by path/URI, not by index row id:

```sql
-- user-data.db
favorite(uri TEXT PRIMARY KEY, label TEXT, added_at INTEGER)
bookmark(id INTEGER PRIMARY KEY, uri TEXT, label TEXT, sort INTEGER)
recent(uri TEXT PRIMARY KEY, kind TEXT, opened_at INTEGER)
tag(id INTEGER PRIMARY KEY, name TEXT UNIQUE, colour INTEGER)
entry_tag(uri TEXT, tag_id INTEGER REFERENCES tag(id) ON DELETE CASCADE, PRIMARY KEY(uri, tag_id))
search_history(id INTEGER PRIMARY KEY, query TEXT, used_at INTEGER)
operation(id INTEGER PRIMARY KEY, kind TEXT, state TEXT, created_at INTEGER)
operation_item(op_id INTEGER REFERENCES operation(id) ON DELETE CASCADE, src TEXT, dst TEXT, temp TEXT,
               state TEXT, bytes_done INTEGER, error TEXT)
trash_item(id INTEGER PRIMARY KEY, original_uri TEXT, trash_path TEXT, size INTEGER, deleted_at INTEGER, expires_at INTEGER)
```

The index schema is in [SEARCH_DESIGN.md](SEARCH_DESIGN.md). Room is the planned access layer if it works with the encrypted SQLite build chosen there.

## Customisation (Phase 10)

Appearance is a single serialisable `AppearanceConfig` (theme, colours, icon style, typography, dashboard layout, browser defaults, navigation, animation level),
stored locally. Presets are named configs; import/export is a signed-in-version JSON file the user saves themselves.
`AppearanceSettings` in Phase 1 is the first slice of it. Unknown or missing stored values fall back to defaults and never crash.
