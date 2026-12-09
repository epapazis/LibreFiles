# Security policy

## Reporting a vulnerability

Please do **not** open a public issue for a security problem. Use GitHub's private reporting:
repository **Security** tab, then **Report a vulnerability** (the maintainer must enable
"Private vulnerability reporting" in the repository settings). Include the version, Android version, and steps to reproduce.

There is no bug bounty.

## Current security status

- Phase 1 has **no security features**: no master password, vault, or encrypted storage. They are designed
  ([docs/SECURITY_DESIGN.md](docs/SECURITY_DESIGN.md)) but not built.
- No independent security audit or certification has been performed, and none is claimed.
- There are no developer backdoors, universal passwords or recovery services, and there never will be.
  If you lose your master password and recovery key, protected data cannot be recovered by anyone.

## Supported versions

Only the latest release receives fixes while the project is pre-1.0.
