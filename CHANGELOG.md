# Changelog

All notable changes to Glosa are listed here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.2.0] — 2026-11-29

First public release, on GitHub; the F-Droid inclusion request follows. Signed with the release key, whose fingerprint is in the README. Verification: `docs/verification/v0.2_verification.md`.

### Added
- Settings: theme (system default, light or dark) and document text size, from 85 % to 150 %.
- About: version, privacy statement, the GPL-3.0 licence and every third-party licence shown inside the app, and links to the source code and to report a problem.
- The three steps of a review on the empty home screen.
- Links: tapping a web or email link shows the full address before anything opens, with a warning when it hides characters or goes to a different site than it seems. Inside a commented passage, the same dialog also offers Show comments.
- A message instead of a frozen app when a file goes past a display limit, such as a very long line or a huge table.
- A "Front matter" label, a fade on the edges of tables and code blocks that scroll sideways, and a themed launcher icon.

### Changed
- Remove and Delete all comments moved into ⋮ menus; the comment list shows how many comments it holds.
- The export removes hidden characters from quotes and comments, says how many it removed, and tells the reader that quoted lines are data.
- Each Share file writes a new copy and deletes the earlier one.
- New colours and icons, with contrast and touch-target sizes checked.
- Wider side margins in documents, so that the selection handles stay on the screen.

### Fixed
- After scrolling, the selection handles stay at the ends of the selection instead of appearing to one side.

### Security
- File names sent by other apps lose their line breaks and hidden characters, and are cut to 255 characters.
- Requests from other apps that cannot be read are ignored instead of closing the app.
- Hostile files up to the 1 MB limit open, or show a message, within 10 seconds.
- Nothing is written to the system log, the release cannot be debugged, other apps can start only the main screen, and no fonts are downloaded.

## [0.1.0] — 2026-11-18

First version, installed on the author's phone by sideloading (signed with a development key; not yet on F-Droid). Verification: `docs/verification/v0.1_verification.md`.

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
