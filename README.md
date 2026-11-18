# Glosa

An Android app to read Markdown files and comment on passages, without ever modifying the original. Comments are exported as plain text with source line numbers and exact quotes, so the author (a person or an AI assistant) can find every passage. v0.1.0 (2026-11-18) is in daily use by its author; it is not yet published on F-Droid.

- No network permission, no accounts, no ads, no telemetry.
- Comments stay on the device, stored in the open [MRSF](https://sidemark.org) format.
- Kotlin + Jetpack Compose, minSdk 26. Built for [F-Droid](https://f-droid.org).

## Documentation

| Document | Description |
|---|---|
| [Project Brief](docs/01_project_brief.md) | Problem, scope, goals and success criteria |
| [v0.1 spec](docs/v0.1_spec.md) | User stories, requirements, anchor rules, export format |
| [Decisions](decisions.md) | Every product and design decision with its reason |
| [Glossary](docs/00_glossary.md) | Domain terms |
| [v0.1 verification](docs/verification/v0.1_verification.md) | Every requirement checked against the build |

## Build

Requires JDK 17 or later and the Android SDK (platform 37).

```
./gradlew :app:assembleRelease     # release APK (v0.1: signed with the local debug key)
./gradlew check                    # unit tests, lint and dependency licence check (NFR-02)
scripts/check_permissions.sh       # declared permissions vs config/permissions_allowlist.txt (NFR-01)
scripts/check_ui_strings.sh        # no UI string literals outside string resources (NFR-06)
```

## License

Source code: [GPL-3.0-or-later](LICENSE). Documentation (`docs/`, `decisions.md`, `README.md`): [CC BY 4.0](docs/LICENSE).
