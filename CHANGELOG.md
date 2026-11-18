# Changelog

All notable changes to Glosa are listed here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.1.0] — 2026-11-18

First version, installed on the PO's phone by sideloading (signed with a development key; not yet on F-Droid). Verification: `docs/verification/v0.1_verification.md`.

### Added
- Open a Markdown file from the file picker, "Open with" or share; a private copy is kept, the original is never written.
- Rendering of CommonMark with GitHub tables, task lists, strikethrough, autolinks, code blocks and front matter.
- Select text in a paragraph, heading, list item, quote, table cell or code block and comment on it; commented passages are highlighted.
- Comment list in source order: jump to a passage, edit, delete, delete all.
- Recent documents, with Remove.
- Export for review by copy or share: file name, fingerprint, line numbers, exact quote and comment.
- Export as a file: an annotated copy of the document (`name.review.md`) with each comment next to its passage in CriticMarkup, shared or saved to a folder.
- The comment field starts sentences with a capital letter.
- Comments stored per document version in the open MRSF v1.0 format.
- Light and dark theme, English and Spanish.
- No network permission; Android backup and device transfer off; F-Droid metadata in English and Spanish.
- Build checks: dependency licences, declared permissions, UI strings.
