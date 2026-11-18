# v0.1 spec — Glosa

**Status:** baseline 2026-11-18
**Brief:** `docs/01_project_brief.md` (baseline 2026-11-18). Scope: decisions.md 2026-11-18 — v0.1 scope, target date and success criteria.
**Format:** Light, streamlined (`decisions.md` 2026-11-18): stories, requirements, data and formats, views in one file.
**Goal of v0.1:** one complete review loop with exact text selection. Claude sends a document, the PO selects passages and comments, exports, and pastes into the Remote Control chat. Claude finds every passage.

**PO confirmations:** renderer, backup, quote rule, removing a document, shared text without a file and signing were confirmed on 2026-11-18 (decisions.md — PO confirmations on the Brief and v0.1 spec).

## 1. User stories

Definition of Done: As a / I want / so that; at least one happy-path and one alternative or error criterion; dependencies stated; INVEST issues noted inline (🟡 with reason and mitigation, no 🔴).

### Open

**US-01 — Open a received document with "Open with".**
As the PO, I want to open a `.md` I just downloaded with the app from "Open with" or share, so that I can review it right after Claude sends it.
- *Given* a `.md` downloaded from the Claude app chat, *when* I choose "Open with" → the app, *then* the document is shown rendered.
- *Given* the same file shared from a file manager, *when* I pick the app in the share sheet, *then* the document is shown rendered.
- *Given* any valid UTF-8 file within the size limit (e.g. a `.txt`), *then* it is rendered as Markdown.
- *Given* a file that is not valid UTF-8 or is larger than the limit (FR-03), *when* I open it, *then* message M3 appears and nothing is stored.
- *Given* a share that carries text but no file, *then* message M4 appears and nothing is stored.
- Dependencies: none.
- INVEST: T🟡 — the MIME type of a `.md` depends on the app that sends it (`docs/research/technical_2026-11-18.md`, Q2). Mitigation: verify with the Claude app download and the Files app on the PO's phone.

**US-02 — Open a document from the app.**
As the PO, I want to open a `.md` from inside the app with the system file picker, so that I can review a file I downloaded earlier.
- *Given* the home screen, *when* I tap Open and pick a `.md`, *then* it is shown rendered.
- *Given* the picker is open, *when* I cancel, *then* I am back on the home screen and nothing changed.
- Dependencies: none.

**US-03 — Return to a recent document.**
As the PO, I want a list of the documents I opened recently, so that I can go back to a review I left halfway.
- *Given* I opened documents before, *when* I open the app, *then* the home screen lists them (name, date, number of comments), newest first; tapping one shows it with its comments.
- *Given* I never opened a document, *then* the home screen shows only the Open action and a short hint.
- *When* I remove a document from the list and confirm (dialog D3), *then* its copy, its comments and its list entry are deleted; the original file is not touched.
- Dependencies: US-01 or US-02 (a document must have been opened); FR-05 (stored copy).

### Read

**US-04 — Read the document rendered.**
As the PO, I want the Markdown rendered as it is meant to look, so that I review the content and not the syntax.
- *Given* a document with headings, emphasis, lists, block quotes, links, tables, task lists and code blocks, *when* it is shown, *then* each element is rendered (CommonMark + GFM).
- *Given* a table or code block wider than the screen, *then* it scrolls horizontally without breaking the page.
- *Given* raw HTML or an image in the document, *then* the HTML is shown as plain text and the image as its alt text; nothing is loaded from the network.
- *Given* a YAML front matter block at the start of the document, *then* it is shown as a code block.
- *Given* the phone is in dark mode or uses a larger font size, *then* the document follows it.
- *Given* an external link, *when* I tap it, *then* it opens in the browser (Could, FR-11).
- Dependencies: US-01 or US-02.
- INVEST: S🟡 E🟡 — rendering CommonMark + GFM with the app's own renderer is the second-largest effort of the week. Mitigation: tables and horizontal scroll are Should (FR-08), so they can move out first; the spike measures the renderer against the fixtures before feature work (§6).

### Comment

**US-05 — Comment on selected text.**
As the PO, I want to select text in the rendered document and attach a comment to it, so that Claude knows exactly which words I mean.
- *Given* the document is shown, *when* I long-press and drag to select text within one block, *then* the selection menu offers "Comment" next to Copy.
- *When* I tap Comment, *then* an editor shows the selected text and a comment field; *when* I save a non-empty comment, *then* it is stored and the passage is highlighted.
- *When* I cancel, or try to save an empty comment, *then* nothing is stored.
- *Given* a highlighted passage, *when* I tap it, *then* its comment (or comments, if several overlap) is shown.
- *Given* a selection inside a table cell or a code block, *then* commenting works the same way.
- *Given* a selection that spans more than one block, *when* I tap Comment, *then* message M1 appears and no comment is created. (Commenting across blocks is Could, FR-16.)
- *Given* a selection whose source text is longer than 4096 UTF-16 code units, *when* I tap Comment, *then* message M2 appears and no comment is created.
- Dependencies: US-04.
- INVEST: E🟡 — the effort depends on the selection approach, unknown until the spike (decisions.md 2026-11-18 — Selection approach decided in a spike), and on source positions for table cells, which the research could not confirm (research §4). Mitigation: the spike comes first and must prove E1–E7 (§3.2); if it fails, the producer brings options to the PO before scope changes; the first fallback is making table-cell comments Should.

### Manage

**US-06 — Review my comments before exporting.**
As the PO, I want a list of the document's comments where I can read, edit, delete and jump to each one, so that I check my review before sending it.
- *Given* a document with comments, *when* I open the list, *then* the comments appear in document order, each with its line number, the first 80 characters of the quote and the comment text.
- *When* I tap a comment, *then* the document scrolls to its passage and emphasises it for 1.5 s.
- *When* I edit a comment and save, *then* the new text is kept; saving is disabled while the text is empty.
- *When* I delete a comment, *then* dialog D1 asks first; only on confirmation is it removed.
- *When* I choose "Delete all comments", *then* dialog D2 asks first; only on confirmation are they all removed.
- *Given* no comments, *then* the list shows "No comments yet. Select text to add one."
- Dependencies: US-05.

### Export

**US-07 — Send my comments to Claude.**
As the PO, I want to export the document's comments as text, so that I can paste or share them into the Remote Control chat and Claude finds each passage without asking.
- *Given* a document with comments, *when* I tap Export, *then* I can copy the export text or share it as plain text (section 3.4).
- *Given* no comments, *then* Export is disabled.
- Dependencies: US-05.

**US-08 — Keep my review.**
As the PO, I want my comments kept when I leave the app or reopen the same file, so that switching to the Claude app or closing the app never loses a review.
- *Given* comments on a document, *when* I switch to another app or the app is closed, and later I come back or reopen the same file, *then* the document and its comments are there.
- *Given* a new version of the file (different content), *when* I open it, *then* it opens as a new document with no comments. Each review round works on a fresh version; re-anchoring comes in a later version.
- *Given* the same bytes under another name (e.g. `name (1).md`), *then* it is the same document version, with its comments; the list shows the name used last.
- Dependencies: US-05.

## 2. Requirements

MoSCoW within v0.1. Verification: **T** automated test (JVM unit unless stated), **D** demonstration on the PO's phone, **I** inspection, **A** analysis with a tool.

### Functional (EARS)

| ID | Requirement | Source | MoSCoW | Verification |
|---|---|---|---|---|
| FR-01 | When the PO opens a `content://` file through "Open with" (`ACTION_VIEW`) or share (`ACTION_SEND` with `EXTRA_STREAM`) whose MIME type is `text/markdown`, `text/x-markdown`, `text/plain` or `application/octet-stream`, the app shall read its whole content and render it as Markdown. | US-01 | Must | D: Claude app download; Files app share |
| FR-02 | When the PO taps Open on the home screen, the app shall launch the system file picker (`ACTION_OPEN_DOCUMENT`) and show the chosen file rendered. | US-02 | Must | D |
| FR-03 | If the file is not valid UTF-8 or is larger than 1,048,576 bytes (1 MiB, about 10× assumption A3), then the app shall stop reading, show message M3 and store nothing. | US-01 | Must | T: decoder and size check, incl. boundary at 1,048,576 / 1,048,577 bytes; D |
| FR-04 | When a document is opened, the app shall compute its fingerprint (SHA-256 of its bytes) and show any comments stored for that fingerprint. | US-08 | Must | T; D |
| FR-05 | When a document is opened, the app shall store a private copy of its text, so that it can be shown again without access to the original file. | US-03, US-08 | Must | T: storage; D: reopen after the app was closed |
| FR-06 | The home screen shall list recently opened documents (name, date, number of comments), newest first; when the PO taps one, the app shall show its stored copy with its comments. | US-03 | Should | D |
| FR-07 | The app shall render CommonMark plus the GFM tables, task list items (read-only), strikethrough and autolink extensions, and fenced and indented code blocks. | US-04 | Must | T: render model of `docs/fixtures/anchor_fixture.md`; D |
| FR-08 | While a table or code block is wider than the screen, the app shall let it scroll horizontally. | US-04 | Should | D |
| FR-09 | The app shall show raw HTML as plain text and images as their alt text, and shall not load any remote resource. | US-04 | Must | T; I |
| FR-10 | The app shall follow the system light/dark setting and the system font scale. | US-04 | Must | D |
| FR-11 | When the PO taps an external link, the app shall open it with the system browser. | US-04 | Could | D |
| FR-12 | When the PO selects text within one block, the app shall offer a "Comment" action in the selection menu. | US-05 | Must | D (spike first) |
| FR-13 | When the PO saves a non-empty comment, the app shall store it with its anchor (section 3.2) and highlight the passage. | US-05 | Must | T: anchors E1–E7 (§3.2); D |
| FR-14 | If the PO cancels or the comment text is empty, then the app shall store nothing. | US-05 | Must | D |
| FR-15 | When the PO taps a highlighted passage, the app shall show the comments on it. | US-05 | Should | D |
| FR-16 | When the PO selects text across several blocks, the app shall allow commenting on it. | US-05 | Could | D |
| FR-17 | The app shall list the document's comments in source order (then by creation time), each with its line number, the first 80 characters of the quote and the comment text. | US-06 | Must | D |
| FR-18 | When the PO taps a comment in the list, the app shall scroll to its passage and emphasise it for 1.5 s. | US-06 | Must | D |
| FR-19 | When the PO edits a comment and saves, the app shall update its text and edit time; while the text is empty, saving shall be disabled. | US-06 | Must | T; D |
| FR-20 | When the PO deletes a comment, the app shall show dialog D1 and remove it only if confirmed. | US-06 | Must | D |
| FR-21 | When the PO chooses "Delete all comments", the app shall show dialog D2 and remove them all only if confirmed. | US-06 | Should | D |
| FR-22 | When the PO taps Export, the app shall build the export text (section 3.4) and offer Copy and Share (`text/plain`). | US-07 | Must | T: export of the §3.4 example; D: paste into the Remote Control chat |
| FR-23 | While the document has no comments, the Export action shall be disabled. | US-07 | Must | D |
| FR-24 | If a share carries no file (`ACTION_SEND` without `EXTRA_STREAM`), then the app shall show message M4 and store nothing. | US-01 | Must | D |
| FR-25 | If a selection spans more than one block, then the app shall not create a comment and shall show message M1. | US-05 | Must | D |
| FR-26 | If the selected source text is longer than 4096 UTF-16 code units, then the app shall not create a comment and shall show message M2. | US-05 | Must | T; D |
| FR-27 | When the PO removes a recent document, the app shall show dialog D3 and, only if confirmed, delete its copy, comments and list entry. | US-03 | Should | T: storage; D |
| FR-28 | When a document starts with a YAML front matter block, the app shall render that block as a code block. | US-04 | Should | T |

### Non-functional

| ID | Requirement | MoSCoW | Verification |
|---|---|---|---|
| NFR-01 | The release APK declares only the permissions on an allow-list kept in the repository. Expected: only the signature permission androidx.core declares for the app itself. In particular: no `INTERNET`, no storage permissions, no `MANAGE_EXTERNAL_STORAGE`. The manifest removes `INTERNET` explicitly (`tools:node="remove"`). | Must | A: `apkanalyzer manifest permissions` on every release APK, compared with the allow-list |
| NFR-02 | Every dependency, transitive ones included, has a licence on an allow-list of FOSS licences; no Google Play Services or Firebase. | Must | A: build-time licence check over the full dependency graph (e.g. Licensee; tool confirmed at Gradle setup) |
| NFR-03 | The app never writes the opened file: it never requests write access and only opens input streams. | Must | T (instrumented): hash of a test file before and after a review session; I |
| NFR-04 | minSdk 26; targetSdk the highest API level supported by AGP 9.5.1 at project creation, recorded in the version catalog. | Must | I: version catalog; D: smoke test on an API 26 emulator |
| NFR-05 | F-Droid build prerequisites: versions pinned in the version catalog; `dependenciesInfo` disabled; no core library desugaring; no baseline profiles; no prebuilt binaries in the repo other than the Gradle wrapper. The full F-Droid scanner and reproducibility check happen before the first public release, not in v0.1. | Must | I |
| NFR-06 | UI texts in Spanish and English through string resources, following the phone language, English by default. | Must | A: a repository script that finds string literals passed to Compose text and label parameters (Android Lint does not cover Compose literals); D: walkthrough in both languages |
| NFR-07 | Android automatic backup disabled, so comments and document copies never leave the phone through it. | Must | I: `allowBackup="false"` and data extraction rules excluding everything |
| NFR-08 | A 40 KB document is shown rendered within 2 s on the PO's phone. The clock starts when the intent is received or the file is picked, and stops when the first screen of rendered text is visible. | Should | D: fixed 40 KB fixture in the repository; device model recorded with the result. The spike confirms the threshold; if it changes, it is logged as a gap |
| NFR-09 | Every action has a TalkBack label, and touch targets are at least 48 dp. | Should | I; D |
| NFR-10 | Automated tests cover the anchor model (E1–E7, §3.2), the MRSF file (round trip, `mrsf_version`, unknown `x_*` fields preserved, `selected_text_hash`), the export format (§3.4 example) and the rendered-to-source position map. | Must | T |
| NFR-11 | Comment files are written atomically (temporary file, then rename); a crash during a write leaves the previous version intact. | Must | T |
| NFR-12 | Reading and rendering run off the main thread, with a progress indicator; a file at the 1 MiB limit opens without an "app not responding" dialog. | Should | D: 1 MiB fixture |

**MoSCoW distribution:** 29 Must, 9 Should, 2 Could out of 40 (72.5% Must).

### Won't (this version)

| Item | Reason | Reconsider |
|---|---|---|
| Mark as resolved | Claude acts on every exported comment; each round starts from a fresh version | Later version, if comments live longer |
| Highlight colours | Not needed to tell Claude what to change | Later version |
| Re-anchoring after the file changed, orphan comments | A new version opens as a new document (US-08) | Later version, following MRSF's re-anchoring steps and orphan rule (decisions.md 2026-11-18 — Comment storage format) |
| In-app text size | The system font scale already applies (FR-10) | Later version |
| Export to a file | The route back to Claude is text (research Q3) | Later version (Brief §7) |
| Sidecar next to the `.md` | See `BACKLOG.md` | Backlog |
| Search in the document | Not part of the review loop | Backlog if needed |

## 3. Data and formats

### 3.1 Stored data

Per document version, in app-internal storage:
- **Text copy:** `<sha256>.md`, the content decoded as UTF-8. A leading UTF-8 BOM is removed. Line endings are normalised to LF, including lone CR. All positions refer to this text.
- **Comments:** `<sha256>.review.json`, an MRSF v1.0 file in its JSON form (decisions.md 2026-11-18 — Comment storage format). Written atomically (NFR-11).
- **Recents index:** name, fingerprint, last opened time, number of comments. Used by FR-06 and FR-27.

`sha256` is the fingerprint of the original bytes, in hex. It identifies the version, so two files with identical bytes are the same document version.

In v0.1 a comment only exists or is deleted. `resolved` is always `false`, so no state diagram is needed.

### 3.2 Anchor

The selection is made on the rendered text. The renderer keeps a **position map** from each rendered character back to its source position, so the anchor always refers to the **source** text. Claude searches for the quote in the repository file, and that file holds the source; MRSF anchors to the source too (decisions.md 2026-11-18 — Comment storage format).

**Rules** (checked against MRSF in `docs/research/mrsf_check_2026-11-18.md`):
1. **Quote = minimal covering source substring**. `selected_text` runs from the source position of the first selected rendered character to the source end of the last one. Markup inside that range stays in it (E1, E3); markup outside it does not. Generated glyphs (bullets, list numbers, task checkboxes) are not text and cannot start or end a selection.
2. **Multi-line selections** inside one block keep the source exactly as it is between the two ends, line breaks and container prefixes (`> `, list indentation) included (E4, E5). A soft line break renders as a space but stays a newline in `selected_text`.
3. **`selected_text_hash`:** lowercase hex SHA-256 of the UTF-8 bytes of `selected_text`.
4. **`line`, `end_line`:** 1-based, `end_line` inclusive. **`start_column`, `end_column`:** 0-based UTF-16 code units within their line, `end_column` excluded.
5. **`x_prefix`, `x_suffix`:** up to 32 UTF-16 code units of source text immediately before and after `selected_text`, crossing lines and blocks; shorter at the start or end of the document. The length follows Hypothesis (research Q7); MRSF has no context fields.
6. **Length limit:** `selected_text` at most 4096 UTF-16 code units (FR-26). This is never more than MRSF's 4096 characters.

**Worked examples** — fixture `docs/fixtures/anchor_fixture.md`, values computed by script. These are the NFR-10 test cases.

| # | Case | Rendered selection | `selected_text` (`\n` = newline) | line–end_line | columns |
|---|---|---|---|---|---|
| E1 | inside emphasis, ending after it | `bold words and` | `bold words** and` | 3–3 | 18–34 |
| E2 | link text | `link` | `link` | 3–3 | 38–42 |
| E3 | starting inside emphasis | `Data: A3` | `Data:* A3` | 5–5 | 3–12 |
| E4 | list item across a soft break | `UTF-8 and continue` | `UTF-8\n  and continue` | 5–6 | 29–14 |
| E5 | block quote across a soft break | `wraps onto` | `wraps\n> onto` | 8–9 | 15–6 |
| E6 | table cell | `alpha` | `alpha` | 13–13 | 2–7 |
| E7 | code block | `42` | `42` | 16–16 | 13–15 |

Expected `x_prefix` / `x_suffix` for E1: `# Fixture\n\nPlain text with **` / ` a [link](https://example.com) h`.

### 3.3 Comment file (MRSF v1.0, JSON form)

Example for E1:

```json
{
  "mrsf_version": "1.0",
  "document": "anchor_fixture.md",
  "x_document_sha256": "45ce05947cfad2bf107f85023263e7b246a1073c22aeb7f34d7c7f0914bda884",
  "x_line_endings": "lf",
  "x_app": "Glosa 0.1.0",
  "comments": [
    {
      "id": "6c1e4f0a-2b7d-4c55-9a51-0f3e2d1c8b7a",
      "author": "Reviewer (Glosa)",
      "timestamp": "2026-11-18T10:00:00Z",
      "text": "Is bold the right emphasis here?",
      "resolved": false,
      "selected_text": "bold words** and",
      "selected_text_hash": "db5f31be3b1f23b80c58e3401e483f21cc6a75d5285fd3c7a770a601fd0a6ed8",
      "line": 3,
      "end_line": 3,
      "start_column": 18,
      "end_column": 34,
      "x_prefix": "# Fixture\n\nPlain text with **",
      "x_suffix": " a [link](https://example.com) h",
      "x_updated": "2026-11-18T10:05:00Z"
    }
  ]
}
```

- **Required MRSF fields:** `mrsf_version`, `document`, `comments`, and per comment `id` (UUIDv4), `author`, `timestamp` (RFC 3339 with offset), `text`, `resolved`.
- **Deviations from MRSF, recorded on purpose:**
  - `document` holds the file name as received, because the repository path is unknown on the phone.
  - Positions refer to the LF-normalised text without BOM; MRSF says nothing about line endings.
- **`author`:** fixed to `Reviewer (Glosa)` in v0.1. A setting for it is left for later.
- **Unknown fields** (other tools' `x_*`) are kept when the app rewrites the file, as MRSF requires.
- **Unknown major versions:** if `mrsf_version` has one, the app refuses to load the file, shows an error and never rewrites it, as MRSF requires. In v0.1 this can only happen after a downgrade.
- **Not used in v0.1:** `reply_to`, `type`, `severity`, `commit` and `anchored_text`.

### 3.4 Export format (for Claude)

Plain-text Markdown. Labels are always in English, whatever the UI language, so every Claude session reads the same structure. Comments appear in source order, then by creation time.

````
# Review comments: anchor_fixture.md

sha256: 45ce05947cfa · 2 comments · Glosa 0.1.0

## 1 — line 3

> bold words** and

Is bold the right emphasis here?

## 2 — lines 5–6

> UTF-8
>   and continue

Split this item in two.
````

- The `sha256` line shows the first 12 hex characters, so Claude can check the export matches the file in the repo.
- Multi-line quotes keep their lines, each prefixed with `> `.

## 4. Flows

All flows are linear, except opening a file, which can end in an error (FR-03, FR-24). Its branches are covered by the acceptance criteria of US-01, so no flow map is needed (`decisions.md` 2026-11-18 — Revision of Project profile).

## 5. Views

| View | Contents | Empty | Loading | Error |
|---|---|---|---|---|
| Home | Open action; recent documents (FR-06) with Remove (FR-27) | Open action + hint "Open a Markdown file to start" | — (local, instant) | — |
| Document | Rendered document with highlights; top bar: name, comment count (opens the list), Export | Document without comments | Progress indicator while the file is read and rendered (NFR-12) | M3 or M4 with a Back action |
| Comment editor (bottom sheet) | Quote excerpt, comment field, Save, Cancel | — | — | — |
| Comment list (bottom sheet) | Comments in source order; per item: edit, delete; menu: Delete all (FR-21) | "No comments yet. Select text to add one." | — | — |

**Messages:**

| ID | English | Spanish |
|---|---|---|
| M1 | In this version a comment can cover one block only. Select text within a single paragraph, item or cell. | En esta versión un comentario solo puede abarcar un bloque. Selecciona texto dentro de un único párrafo, elemento o celda. |
| M2 | This selection is too long for a comment (max. 4096 characters). | La selección es demasiado larga para un comentario (máx. 4096 caracteres). |
| M3 | This file can't be opened: it isn't UTF-8 text or it is larger than 1 MB. | No se puede abrir este fichero: no es texto UTF-8 o supera 1 MB. |
| M4 | Share the file itself, not its text. | Comparte el fichero, no su texto. |

**Confirmation dialogs (irreversible actions):**
- **D1** — Delete a comment: "Delete this comment?" / "¿Borrar este comentario?" — Cancel / Delete.
- **D2** — Delete all: "Delete all N comments on this document?" / "¿Borrar los N comentarios de este documento?" — Cancel / Delete all.
- **D3** — Remove a document: "Remove this document and its N comments from the app? The original file is not touched." / "¿Quitar este documento y sus N comentarios de la app? El fichero original no se toca." — Cancel / Remove.

## 6. Technical approach (for the spike and the code; not requirements)

Based on `docs/research/technical_2026-11-18.md`:

- **Parser:** commonmark-java 0.32.0 with the GFM extensions, the YAML front matter extension and source spans. 0.32.0 avoids the crash below API 30 without desugaring.
- **Renderer:** the app's own Compose renderer. Each text block becomes one `AnnotatedString`, plus the position map that the anchor needs; ready-made renderers do not expose that map. Fallback if the renderer eats the schedule: mikepenz multiplatform-markdown-renderer for layout, with the app's own text blocks.
- **Selection** (decisions.md 2026-11-18 — Selection approach decided in a spike). Candidates:
  1. `SelectionContainer` + `SelectionState`, with source offsets carried as annotations — works only if `selectedTexts` keeps them;
  2. a read-only `BasicTextField` per block, which exposes the exact selection range, with the "Comment" item added through `appendTextContextMenuComponents` (shown in official samples on text fields); rich styling to be checked;
  3. a `TextView` inside `AndroidView` with a custom `ActionMode`.

  Plan B: selection drawn by the app itself.
- **Spike exit criteria, by 2026-11-20:**
  - a selection approach chosen;
  - E1–E7 reproduced on the device, table cell and code block included;
  - NFR-08 measured.

  If it fails or runs late, options go to the PO.
- **Opening:**
  - intent filters for `VIEW` and `SEND`, `content` scheme only, on the four MIME types in FR-01;
  - the whole text is read at once, because a file from "Open with" gives no lasting access (research Q2).
- **Storage:** `filesDir/documents/<sha256>.review.json` (MRSF) and `<sha256>.md`; kotlinx.serialization, keeping JSON elements as they are, so unknown `x_*` fields survive a rewrite.
- **Modules:**
  - `:app` (Compose UI);
  - `:core:markdown` (pure Kotlin/JVM: commonmark → render model with the position map);
  - `:core:anchoring` (pure Kotlin/JVM: anchor model, MRSF file, export).

  The two core modules are tested on the JVM with the fixtures in `docs/fixtures/`.
- **Build:**
  - AGP 9.5.1, Kotlin 2.4.21, Compose BOM 2026.09.00, Gradle 9.9.1, all pinned in `gradle/libs.versions.toml`;
  - `INTERNET` removed in the manifest;
  - fastlane metadata at the repository root (`en-US`, `es-ES`);
  - `CHANGELOG.md` at the root.
- **Signing:**
  - v0.1 builds are debug-signed on the PC; the debug keystore stays in `~/.android/`, outside the repo, so updates install over each other without wiping data;
  - a release key is created and kept by the PO, outside the repo, before the first public release;
  - `.gitignore` excludes keystores and `keystore.properties`.

# 01 — Project Brief — Glosa

**Status:** baseline 2026-11-18
**Profile:** Light, streamlined (`decisions.md` 2026-11-18). This Brief covers the whole product; each version gets its own spec, starting with `docs/v0.1_spec.md`.

**App name:** Glosa; the repository folder keeps the working name `md_editor` (decisions.md 2026-11-18 — App name: Glosa).

## 1. Problem

The PO works with Claude Code from the phone through Remote Control. Claude writes Markdown documents in the project repository: specs, plans, decision logs. Reviewing them from the phone is clumsy today:

- The PO has to read the file on the PC, or Claude sends it in pieces in the chat and the PO answers piece by piece. In a previous project the chat channel did not tell Claude which message a reply quoted, so the workaround was one piece per message (a previous project's methodology notes, 2026-11-14).
- Pointing at one sentence means retyping or describing it, and Claude then has to search for it.

**Impact:** the PO reviews "quite a lot" of documents per week (PO, 2026-11-18). *Assumption A1:* at least 5 documents per week across projects; not measured.

**Existing options** (`docs/research/alternatives_2026-11-18.md`):
- No Markdown reader or editor on F-Droid lets the user comment on passages; 9 were checked.
- Free e-book readers that annotate `.md` either do not render it properly or export rendered text and pages instead of source lines.
- Tools that send comments back to an AI agent need a computer or a cloud service, plus the network.
  - Plannotator runs on the PC and reaches the phone over Tailscale.
  - Claude Docs is closest to the need, but cloud-hosted and not free software.
- Both were considered and set aside (decisions.md 2026-11-18 — Build the app).

## 2. Proposed solution

An Android app that renders a Markdown file, lets the PO select text and comment on it, and exports the comments so that Claude can find each passage in the source file without asking.

## 3. Context diagram

```
 Claude Code session (PC, repo)
   │  sends the .md (file in the Claude app chat)
   ▼
 Claude app (phone) ──download / "Open with"──► the app
                                                 │  reads the .md (SAF, read-only)
                                                 │  keeps a text copy + comments in app storage
                                                 ▼
 Claude app, Remote Control chat ◄──export: copy / share──┘
   │
   ▼
 Claude Code session reads the comments and edits the .md in the repo

 The app has no network access.
```

## 4. Stakeholders

| Stakeholder | Relationship | Main interest |
|---|---|---|
| PO | Only user, decides scope | Review Claude's documents from the phone in any project, pointing at passages by selection |
| Claude (Claude Code sessions) | Reads the exported comments | Exact location of every commented passage, no follow-up question needed |
| Future F-Droid users | Possible users of a public release | A free, offline Markdown annotator |
| F-Droid maintainers | Would build and publish the app | Builds that meet F-Droid's inclusion rules |

## 5. Users

| Role | Main goal |
|---|---|
| PO | Comment on precise passages of a Markdown document on the phone and send the comments to Claude |

## 6. Project goals

- **G1** — Pointing at a passage from the phone takes a selection, not a description.
- **G2** — Claude finds every commented passage from the export alone.
- **G3** — The reviewed file is never modified.
- **G4** — The app stays free software with no network access and FOSS dependencies only, so it can be published on F-Droid. F-Droid's build scanner and reproducibility check are run before the first public release.
- **G5** — The app serves reviews in any Claude Code project, not only this one.

## 7. Scope

**v0.1 (decisions.md 2026-11-18 — v0.1 scope, target date and success criteria):**
- Open a `.md` from the file picker and from "Open with"/share.
- Render CommonMark + GFM: tables, task lists, code blocks.
- Select text and add a comment.
- Comment list: view, edit, delete, jump to the passage.
- Comments saved per document version in app storage, as JSON in the MRSF v1.0 format (decisions.md 2026-11-18).
- Export for Claude by copy or share: file name, document fingerprint, source line numbers, exact quote, comment.
- Light/dark theme following the system. UI in Spanish and English.
- Spec-level Should items: recent documents, "Delete all comments", removing a document (`docs/v0.1_spec.md`).
- **Repository deliverables** (PO request, 2026-11-17): README, LICENSE, CHANGELOG, Gradle version catalog, fastlane metadata in es/en.

**Later versions (from the PO's initial request, after v0.1):** mark as resolved; highlight colours; re-anchoring when the file changed, with orphan comments; in-app text size (the system font scale applies from v0.1); export to a file.

**Out (see `BACKLOG.md`):** sidecar file next to the `.md`; sync, collaboration, editing, accounts, any network; a Claude Code skill that applies the comments.

## 8. Constraints, assumptions and risks

**Constraints**
- *Technical:* every non-negotiable in `decisions.md` 2026-11-18 — Non-negotiable constraints, listed there in full (licence, no telemetry, ads or accounts, no `INTERNET`, FOSS dependencies, Kotlin + Compose with minSdk 26, reproducible builds, SAF only and never `MANAGE_EXTERNAL_STORAGE`, the `.md` is never written).
- *Time:* v0.1 by 2026-11-25.
- *Budget:* none. Free tools only.
- *Organizational:* the PO is the only reviewer and tester and works mostly from the phone; Claude writes the code.
- *Regulatory:* GPL-3.0-or-later and F-Droid's inclusion policy. No personal data leaves the device (section 9).

**Assumptions**
- *Users:* A2 — only the PO uses the app until a public release is decided.
- *Data:* A3 — documents are UTF-8 Markdown up to about 100 KB. The largest documents in a previous project are 26–38 KB.
- *Infrastructure:*
  - A4 — Claude builds the APK on the PC, debug-signed, and sends it through the Claude app; the PO installs it by sideloading (to test). The Android SDK and JDK 21 are already on the PC (checked 2026-11-18).
  - A6 — documents reach the phone as files Claude sends in the Claude app chat, and the PO opens them with another app. Checked 2026-11-18 with a test file.
- *Process:* A5 — the export reaches the Remote Control chat by copy/paste. Sharing text into the Claude app works according to user reports; sending files through Remote Control may fail (`docs/research/technical_2026-11-18.md`, Q3).

**Risks**

| # | Risk | Mitigation |
|---|---|---|
| R1 | No selection approach gives exact source positions | Spike first, exit by 2026-11-20 (`docs/v0.1_spec.md` §6); options to the PO if it fails |
| R2 | The app's own renderer takes too long within seven days | Tables and horizontal scroll are Should; fallback to a ready-made renderer for layout (spec §6) |
| R3 | Table cells have no source positions in commonmark-java | Spike checks it (E6); fallback: table-cell comments become Should |
| R4 | The Claude app or Remote Control changes how shared text arrives | Export is plain text; copy/paste always works |
| R5 | MRSF is a draft and may change | App data lives in `x_` fields; a migration is possible because each file states `mrsf_version` |
| R6 | Uninstalling, or changing the signing key, deletes all comments and copies | Comments are short-lived (exported every round); debug key kept on the PC; release key created once by the PO |

If the plan slips, **the date holds and scope gives way** (decisions.md 2026-11-18 — PO confirmations on the Brief and v0.1 spec). Could and Should items go first. Then table-cell comments become Should.

## 9. Privacy consideration

Documents may contain project details. Each document and its comments stay on the phone:
- **Stored:** the app reads the document through SAF and keeps, in its private storage, the comments plus a copy of the document's text. The copy is needed because a file opened through "Open with" grants no lasting access (`docs/research/technical_2026-11-18.md`, Q2).
- **Retention:** copies and comments are kept until the PO removes the document in the app (FR-27) or uninstalls it. Uninstalling removes app storage.
- **Backup:** Android's automatic backup would copy app storage off the device, so it is disabled (PD5). The cost is that nothing can be recovered after a phone change.
- **Export:** nothing leaves the device unless the PO exports it. "Copy" puts the export on the clipboard, where the keyboard app or a clipboard-sync service may read it; "Share" does not use the clipboard.

## 10. Success criteria

- **SC1** — By 2026-11-25 (v0.1 date), the PO completes the full loop on a real document from another project. The loop: receive the document, comment on at least 3 passages, export, paste into the Remote Control chat. Claude then locates every commented passage in the repository file without asking.
- **SC2** — Of the comments exported between v0.1 installation and 2026-12-23, at most 1 in 20 needs a clarifying question.
  - A clarifying question means Claude asks which passage is meant, or acts on the wrong one.
  - After each review round, the PO tells the producer whether that happened, and the producer keeps the tally in `docs/verification/sc2_tally.md`.
  - If fewer than 20 comments are exported by then, the criterion is reported as not assessable.
- **SC3** — The reviewed file is never written. At every release a test compares the file's hash before and after a review session, and the app never requests write access to it.
- **SC4** — From v0.1 on, every release APK declares only the allowed permissions, with no `INTERNET` (`apkanalyzer manifest permissions`). Every dependency, transitive ones included, passes a build-time FOSS licence check.
- **SC5** — Within 4 weeks after v0.1 is installed on the PO's phone, the PO has used the app to review documents in at least 2 projects other than this one (G5).

## 11. Time horizon

As soon as possible. v0.1 target: **2026-11-25** (decisions.md 2026-11-18). Later versions follow in short iterations.

## 12. Pending decisions

- ~~PD1~~ — v0.1 scope: resolved 2026-11-18 (decisions.md — v0.1 scope, target date and success criteria).
- ~~PD2~~ — v0.1 target date: resolved 2026-11-18, 2026-11-25 (same entry).
- ~~PD3~~ — Text selection approach: moved to the spike, before feature code (decisions.md 2026-11-18 — Selection approach decided in a spike).
- ~~PD4~~ — App name: resolved 2026-11-18, **Glosa**; applicationId `io.github.fredericgil.glosa`, host GitHub (decisions.md — App name: Glosa).
- ~~PD5~~ — Android automatic backup: resolved 2026-11-18, disabled (decisions.md — PO confirmations on the Brief and v0.1 spec).

# Decision log — Glosa

Captures all relevant project decisions: analysis, design decisions with functional consequences, and gaps detected during implementation.

Entry format:

```
### [DATE] — [BRIEF TITLE]

- **Status:** active
- **Decision:** what was decided
- **Context:** why this needed to be decided
- **Alternatives discarded:** what was considered and why it wasn't chosen
- **Consequences:** what this implies going forward
```

---

### 2026-11-18 — Project profile: Light

- **Status:** ~~active~~ superseded — see 2026-11-18 — Revision of Project profile: Light, streamlined
- **Decision:** md_editor follows the Light profile of the SDD template (`CLAUDE.md`): 03+04+05 merged into `03_requirements.md`; 06/07/08 only if applicable, each omission declared here before it happens.
- **Context:** one user (the PO), no complex business rules, and the PO wants to iterate fast. The PO accepted the producer's recommended defaults for the kickoff questions not answered explicitly ("¿podemos decidir e iterar rápido?", 2026-11-18).
- **Alternatives discarded:** Full profile — too heavy for a personal tool meant to ship quickly.
- **Consequences:** comment anchoring has its own lifecycle and its flows branch, so 06 (data model) and 07 (flow map) are likely to apply once that part of the scope is specified.

---

### 2026-11-18 — Project language: English (docs and code), Spanish (conversation)

- **Status:** active
- **Decision:** `docs/`, `decisions.md`, `BACKLOG.md`, `README.md`, code and commits are written in English. The PO and Claude talk in Spanish. The app's UI texts and the F-Droid metadata are in Spanish and English (PO's request, 2026-11-17).
- **Context:** same convention as a previous project; keeps the door open to a public release. Accepted as the producer's default (see the profile entry).
- **Alternatives discarded:** Spanish docs — lower friction for the PO, but would need translating for a public release.
- **Consequences:** the PO reviews English specs; content is discussed in Spanish.

---

### 2026-11-18 — Working model: PO + producer + subagents (carried over from a previous project)

- **Status:** active
