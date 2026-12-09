# Security design (Phases 2 and 7)

**Nothing in this document is implemented yet, and nothing here has been audited.** It is the plan that the code will be reviewed against.
No cryptographic primitive is invented: only reviewed libraries and platform APIs are used.

## Assets and adversaries

Protected: master password, saved network credentials and keys, vault contents and metadata, the search index (file names, paths, text snippets), thumbnail caches.

| Adversary | In scope? | Notes |
| --- | --- | --- |
| Someone with the unlocked or locked phone, no password | Yes | Lock screen of the app, delays, no plaintext at rest |
| Someone who copies the app's files off the device (backup, forensic image, rooted phone) | Yes | Offline guessing: protection comes from Argon2id cost and password strength, **not** from attempt counters |
| Other apps on the device | Yes | Private storage, no exported components, no secrets in logs or clipboard by default |
| Malicious files (archives, documents) | Yes | Extraction limits, path-traversal and symlink checks, no script execution |
| Network attackers | Yes, for optional network features | TLS validation, SSH host-key pinning on first use with warnings |
| Malware with root, or a compromised OS | No | Cannot be defended against by an app |
| Targeted attacks on the live, unlocked process (memory inspection) | No | Keys are held in memory while unlocked; they are cleared on lock |

## Key hierarchy

```
master password
   │  Argon2id (random 16-byte salt, per-device benchmarked cost, parameters stored with the record)
   ▼
KEK  (key-encryption key, 256-bit, never stored)
   │  AES-256-GCM unwrap (AAD = format version ‖ KDF parameters)
   ▼
MDK  (master data key, random 256-bit, generated once on this device)
   │  HKDF-SHA-256 with a fixed label per purpose
   ├── credentials key   "librefiles/credentials/v1"
   ├── vault key         "librefiles/vault/v1"
   ├── index key         "librefiles/index/v1"
   └── backup key        "librefiles/backup/v1"

MDK is also stored wrapped by:
   • a recovery key (random 256-bit, shown once as text, never stored by the app)
   • an Android Keystore key that needs biometric authentication (only if the user enables biometrics)
```

- **The password is never used as an AES key and never stored in any form.** A wrong password makes the GCM unwrap fail; that failure *is* the verification, so there is no separate password hash to attack.
- **Changing the password** re-wraps the MDK only; no data is re-encrypted. **Rotating the MDK or a purpose key** re-encrypts what that key protects (for the vault, only the per-file keys are re-wrapped, not the file data).
- **Argon2id** from a reviewed library (BouncyCastle is the candidate, see [DEPENDENCIES.md](DEPENDENCIES.md)). Cost is chosen by benchmarking on the device at setup, targeting a unlock time the user finds acceptable, never below the OWASP-published minimum for Argon2id
  (19 MiB memory, 2 passes, 1 lane at time of writing; re-check before release). Low-memory devices are a known risk (see [RISKS.md](RISKS.md)).
- **Records** (credentials, index pages, vault entries) are AES-256-GCM with a fresh random 96-bit nonce under a key derived per record from the purpose key, so no key ever encrypts enough messages for random-nonce collisions to matter. Record id and type are authenticated as associated data.
- **Password strength** is checked locally (length first; a small bundled common-password list), with feedback but no network lookup.

## Application lock

- Setup is mandatory before any other screen. Manual lock, configurable inactivity timeout, and optional lock on leaving the app and on screen-off (a dynamically registered `ACTION_SCREEN_OFF` receiver).
- Locking drops the MDK and derived keys from memory and closes encrypted databases.
- **Failed attempts** add increasing delays (for example none for the first few, then 30 s doubling to a cap of one hour). There is **no wipe-on-failure**: a legitimate user is never locked out of their own data permanently.
  The counter is stored in app-private storage; it slows on-device guessing only, which is why the KDF cost matters most.
- Sensitive screens (vault, credentials, unlock) set `FLAG_SECURE`, and `setRecentsScreenshotEnabled(false)` on Android 13+, so recents thumbnails and screenshots don't leak them.
- Notifications never contain file names from the vault or credentials.

## Biometrics

- `BiometricPrompt` with a `CryptoObject`: a Keystore AES key created with user authentication required, invalidated by new biometric enrolment (the default). The key unwraps a copy of the MDK.
- Strong (Class 3) biometrics only for key use. Combining device credential with a `CryptoObject` works from Android 11 (API 30); on Android 8–10 the fallback is the master password.
- If enrolment changes and the key is invalidated, biometrics are switched off, the password is required, and re-enabling is offered. **Biometrics never replace the password as the recovery method and are not a bypass.**
- StrongBox-backed keys are used where the device offers them.

## Recovery

Optional. A random 256-bit recovery key, shown once for the user to write down or save, wraps a second copy of the MDK.
The app states plainly: **if you lose both the master password and the recovery key, your protected data is permanently lost.** There is no developer backdoor, escrow, or reset service.

## Credential manager (Phase 7)

SMB, SFTP, FTP, WebDAV passwords, tokens and private keys are stored only as AES-256-GCM records under the credentials key, in an encrypted database.
Revealing a secret needs a fresh authentication. Secrets never go in logs, notifications or the clipboard unless the user asks to copy (with a short auto-clear).
"Test connection" is an explicit user action.

## Vault (Phase 7)

- Each file gets a random per-file key, wrapped by the vault key. File data uses chunked authenticated encryption (a reviewed streaming-AEAD implementation, e.g. Tink's, to be verified before use) so truncation or reordering is detected.
- **File names, folder structure and file metadata live in an encrypted database**, not in the storage file names. Stored blobs have random names.
- **No plaintext temporary files.** Import encrypts as it streams. Export decrypts straight into the destination. Viewers read decrypted data through a proxy file descriptor (`StorageManager.openProxyFileDescriptor`, API 26) or in-memory streams. Thumbnails are encrypted too, or not cached.
- The vault is excluded from search indexing unless the user enables it.
- Honest limits: on flash storage, deleting a file cannot be guaranteed to erase it, so the app does not promise secure deletion. It relies on encryption instead. Losing the keys loses the data.

## Search index at rest

The index contains file names, paths and text snippets, which can be sensitive. Plan: encrypt it (SQLCipher, keyed from the index key), search only while unlocked, and clear sensitive temporary data on lock.
**Open decision:** background indexing while the app is locked would need a key available without the password (for example a Keystore key that requires only device unlock).
That weakens the guarantee, so the default is: *index updates run only while the app is unlocked*, with the trade-off explained and an optional, clearly labelled alternative. To be decided with real measurements in Phase 4.

## Archives and parsing

Limits on total extracted size, entry count, nesting depth and compression ratio (zip bombs); entries are rejected if their normalised path leaves the destination or if they are symlinks pointing outside it; a destination preview is shown before extraction.
Documents are parsed with time, memory and size limits; nothing is executed; encrypted documents are skipped.

## Network (Phase 8)

TLS certificates are validated with the system trust store; there is no "trust everything" option. SSH host keys are remembered on first use and a change is a loud warning. FTP and other plaintext protocols are off by default and show a warning when enabled.
Local Wi-Fi sharing uses a one-time token in a QR code, explicit approval on the receiving side, and an expiry.

## Backup and restore (Phase 7)

Backups are local files the user exports. Credentials are never included in plaintext; an encrypted credentials backup needs explicit consent and a separate backup password or the recovery key. Imports show a preview and conflict choices and verify an integrity tag before touching anything.

## What this design does not claim

No independent audit or certification. No protection against a compromised OS. No guaranteed secure deletion. No recovery without the password or recovery key.

## Security tests required before release

Wrong-password handling and throttling; key invalidation after biometric change; credential and vault round-trips including tampered ciphertext (must fail); no plaintext in app storage after import (byte search of files and databases);
malicious-archive corpus (traversal, symlinks, bombs); certificate-validation failures; permission revocation. Results will be published in a security test report. None exist yet.
