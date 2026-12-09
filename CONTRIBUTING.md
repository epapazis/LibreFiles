# Contributing

Thank you for helping. A few rules keep the project's promises intact.

## Build and test

```bash
./gradlew test lintDebug assembleDebug
```

Pure Kotlin logic belongs in `core/common` (or a similar Android-free module) so it can be unit tested without a device.

## Non-negotiables (pull requests that break these are closed)

1. **No advertising, analytics, telemetry, tracking or hidden network communication.** No exceptions for "anonymous" or "opt-out" variants.
2. **No new permission** without a written justification in the pull request. A network permission is allowed only in an
   isolated optional module, together with a reviewed update to `scripts/privacy-check.sh`.
3. **No new dependency** without recording its licence, maintenance state, network behaviour and tracking behaviour in
   `docs/DEPENDENCIES.md`. Licences must be compatible with Apache 2.0.
4. **Never delete or overwrite user files without explicit confirmation.** Never claim atomicity a storage provider can't give.
5. **No homemade cryptography.** Use reviewed libraries and the design in `docs/SECURITY_DESIGN.md`.
6. **No fake features.** A button that does nothing, or a screen that pretends, is a bug.
7. **Tests with logic changes.** Don't state that something was tested or audited unless it was run and passed.
8. **No secrets in Git**: no keystores, passwords or tokens.

## Pull request checklist

- [ ] `./gradlew test lintDebug assembleDebug` passes
- [ ] Manifest and dependency changes explained
- [ ] User-visible text is in string resources
- [ ] Accessible: content descriptions, 48dp touch targets, contrast
- [ ] Docs updated (`CHANGELOG.md`, and the relevant file in `docs/`)

## Licence

By contributing you agree that your contribution is licensed under the Apache License 2.0.
