# Search design (Phase 4)

Everything is local. No cloud service, no model download, no network. Not built yet.

## Index schema

```sql
-- index.db (encrypted; see SECURITY_DESIGN.md). Everything here can be rebuilt from storage.
root(id INTEGER PRIMARY KEY, uri TEXT UNIQUE NOT NULL, kind TEXT NOT NULL,        -- file | saf | mediastore | remote
     label TEXT NOT NULL, included INTEGER NOT NULL DEFAULT 1,
     last_scan_at INTEGER, last_scan_status TEXT);                                -- ok | partial | inaccessible

entry(id INTEGER PRIMARY KEY, root_id INTEGER NOT NULL REFERENCES root(id) ON DELETE CASCADE,
      parent_id INTEGER REFERENCES entry(id) ON DELETE CASCADE,
      name TEXT NOT NULL, name_folded TEXT NOT NULL, ext TEXT, mime TEXT,
      is_dir INTEGER NOT NULL, hidden INTEGER NOT NULL, size INTEGER NOT NULL, modified_at INTEGER NOT NULL,
      scan_generation INTEGER NOT NULL,
      content_state TEXT NOT NULL DEFAULT 'none');   -- none | indexed | skipped:<reason> | failed:<reason>
CREATE INDEX entry_parent ON entry(parent_id);  CREATE INDEX entry_ext ON entry(ext);
CREATE INDEX entry_size ON entry(size);         CREATE INDEX entry_modified ON entry(modified_at);

-- Filename search. Two tokenizers: words and prefixes, and trigrams for substring and typo-tolerant matching.
CREATE VIRTUAL TABLE name_words USING fts5(name, content='entry', content_rowid='id', tokenize='unicode61 remove_diacritics 2');
CREATE VIRTUAL TABLE name_tri   USING fts5(name, content='entry', content_rowid='id', tokenize='trigram');

-- Document text, in chunks so results can show a page, line or section.
content_chunk(id INTEGER PRIMARY KEY, entry_id INTEGER NOT NULL REFERENCES entry(id) ON DELETE CASCADE, locator TEXT NOT NULL); -- page:3 | line:120
CREATE VIRTUAL TABLE content_fts USING fts5(body, content='', tokenize='unicode61 remove_diacritics 2');

media_meta(entry_id INTEGER PRIMARY KEY REFERENCES entry(id) ON DELETE CASCADE,
           width INTEGER, height INTEGER, duration_ms INTEGER, exif_taken_at INTEGER, camera TEXT,
           artist TEXT, album TEXT, title TEXT, genre TEXT, bitrate INTEGER, fps REAL);
file_hash(entry_id INTEGER PRIMARY KEY REFERENCES entry(id) ON DELETE CASCADE,
          size INTEGER NOT NULL, modified_at INTEGER NOT NULL, sha256 BLOB, phash INTEGER); -- reuse only while size+mtime match
```

Triggers keep the FTS tables in step with `entry`. Entries not seen in the latest `scan_generation` are deleted.
The `trigram` tokenizer needs SQLite 3.34 or newer. **Whether the chosen SQLite build has FTS5 and `trigram` is checked by a test
that runs on a device (`sqlite_compileoption_used('ENABLE_FTS5')` and creating a trigram table), not assumed.**
Android's built-in SQLite does not guarantee either, which is why a bundled build is planned (see [DEPENDENCIES.md](DEPENDENCIES.md)).

## Indexing pipeline

1. A scanner walks only the roots the user selected and respects exclusions, hidden-file and file-type settings and a maximum file size.
2. A scan stores metadata first (cheap), so filename search works within seconds of adding a folder. Content extraction is a second, lower-priority pass.
3. Re-scans are incremental: compare size and modified time, re-read only what changed.
4. Runs in WorkManager with battery-not-low (and optionally charging / idle) constraints. It can be paused, resumed, rebuilt and cleared from the indexing control centre,
   which shows progress, indexed count, failed count, database size and last run. Nothing scans continuously.
5. Content extractors run in a bounded sandbox: size, time, memory, page and nesting limits; no scripts, macros or embedded code are run;
   password-protected files are skipped (state `skipped:encrypted`), never decrypted.
6. The vault is never indexed unless the user turns that on.

**Coverage honesty.** Each root shows its real state: indexed (date), partly indexed, not yet indexed, or inaccessible (permission revoked, volume removed).
A result list states which roots it covered. A search never implies it looked somewhere it did not.

## Query language

Case-insensitive keywords; field names are lower case.

```
query    = or ;
or       = and { "OR" and } ;
and      = unary { [ "AND" ] unary } ;          (* adjacent terms mean AND *)
unary    = "NOT" unary | "-" atom | atom ;
atom     = "(" or ")" | term ;
term     = [ field ":" ] value ;
value    = word | quoted | compare | range ;
compare  = ( ">" | ">=" | "<" | "<=" ) operand ;
range    = operand ".." operand ;
quoted   = '"' { char | "\" any } '"' ;
word     = { char | "\" any } ;                 (* "\" escapes spaces, quotes, colons, parentheses *)
```

| Field | Meaning |
| --- | --- |
| `name:` | filename contains word, prefix (`inv*`) or phrase |
| `ext:` / `type:` | extension; or a group: `image video audio document archive pdf` |
| `size:` | `>100MB`, `<500MB`, `10MB..500MB`. `MB` = 1,000,000 bytes, matching how sizes are displayed; `MiB` = 1,048,576 |
| `date:` `modified:` | `today`, `yesterday`, `7d`, `2w`, `3m`, or an ISO date: modified within that window/day, in the device's time zone |
| `before:` / `after:` | modified time earlier/later than an ISO date |
| `path:` / `in:` | path contains text; or a named location (`downloads`, `dcim`, an indexed root label) |
| `content:` | full-text match inside documents (indexed content only) |
| `hidden:` / `duplicate:` | `true` or `false` |
| `case:` | `case:sensitive` switches name matching to case-sensitive for the whole query |
| `fuzzy:` | `fuzzy:true` turns on typo tolerance (trigram candidates re-ranked by edit distance) |

Terms with no field search file names. Parse errors are values, not exceptions: a position range plus a message such as
`Unexpected ")" at 14: there is no matching "("`, and a suggested fix. The search box offers field-name and value completion from the grammar.

## Natural language

A local rule-based translator, not a model. It recognises phrases and produces the structured query, and **the structured query is always shown**
so the user can see and edit what was searched:

| You type | Becomes |
| --- | --- |
| `large videos` | `type:video size:>=100MB` ("large" threshold is a setting) |
| `pdf invoices` | `type:pdf name:invoice` |
| `photos from 2025` | `type:image after:2025-01-01 before:2026-01-01` |
| `files modified yesterday` | `modified:yesterday` |
| `documents larger than 10 MB` | `type:document size:>10MB` |
| `files containing "project report"` | `content:"project report"` |
| `old downloads` | `in:downloads before:<today minus the "old" threshold>` (default 1 year) |

Input that is already valid query syntax is never reinterpreted. Optional on-device models may come later; they are off by default, never required, and never upload anything.

## Ranking

Order: exact name match, name prefix, word match, then trigram/fuzzy matches; then more recent modification; then shorter path.
Content hits are ranked by FTS5 `bm25`. Weights are constants in one file with tests, to be tuned against real indexes, not guessed ahead of that.

## Duplicates and images

Group by size, then compare SHA-256 (computed lazily and cached), and offer a byte-for-byte check before anything is deleted.
Similar images use a perceptual hash (difference hash) with a user-adjustable distance, and are always labelled "similar", never "duplicate".
Files that only share a name are shown separately. Nothing is ever deleted automatically.

## Performance

No speed numbers are promised. Phase 4 adds benchmarks (indexing throughput, query latency at 10k / 100k / 1M entries, index size) on a low-end and a high-end device and publishes what they measure.
