# Technical research — Markdown on Android, intents, selection, F-Droid, anchoring

> **Origin:** general-purpose researcher subagent launched by the producer, 2026-11-18. Supporting material, not a spec document.\
> **Verification status:** the researcher checked each claim against a primary source (GitHub API, raw repo files, Maven metadata, AAR bytecode, AOSP source, official docs), except those marked **unverified**. The producer has not re-checked the claims. Third-party content was treated as data.

## 1. Summary

- **commonmark-java 0.32.0 (2026-11-01)** is the safest parser for v0.1. It is BSD-2, actively maintained, and covers GFM through separate extensions. It gives source positions per node: line, column, string index and length. Versions 0.24.0 to 0.31.0 crash on Android below API 30 unless core library desugaring is enabled (issue #457). 0.32.0 fixes this and supports minSdk 24.
- **mikepenz multiplatform-markdown-renderer 0.46.0 (2026-10-13)** is the strongest ready-made Compose renderer. It is Apache-2.0 and built on JetBrains `markdown`. Every component receives the parser node, which carries character start and end offsets. Its core has no network dependencies. Tasks.org, an F-Droid app, uses it.
- **Markwon and compose-richtext are weak choices.** Markwon has had no release since 2021-02-08, is View-based, and depends on commonmark 0.13.0, which has no source positions. compose-richtext describes itself as "very experimental", is still in alpha, and pins commonmark 0.26.0, which has the crash above.
- **Files from "Open with" or share get no persistable permission.** Android's Files app sends `ACTION_VIEW` / `ACTION_SEND` without `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`, so `takePersistableUriPermission` is not possible. Assessment: copy the text into the app when the file is opened.
- **The MIME type of `.md` varies.** `text/markdown` is the platform mapping only from Android 11. Mature F-Droid apps (Markor, MarkReader) also accept `text/x-markdown`, `text/plain`, `text/*` and `application/octet-stream`.
- **There is no official documentation on sharing into the agent's Android chat app.** User reports say text and images can be shared into it, and that file attachments through the remote session fail silently on some devices. Assessment: plain text (share or copy) is the most robust route back to the agent.
- **`SelectionState` is in stable Compose foundation 1.12.0 / 1.12.1** with no experimental marker. It gives the selected text per Text composable, not offsets. A custom selection-menu item can be added with `Modifier.appendTextContextMenuComponents`, stable since 1.9.0.
- **F-Droid rejects the build unless dependency metadata is disabled** (`dependenciesInfo { includeInApk = false; includeInBundle = false }`). None of the common AndroidX artifacts checked adds the `INTERNET` permission.

## 2. Findings per question

### Q1 — Markdown parsing and rendering

| | commonmark-java | JetBrains `markdown` | mikepenz renderer | compose-richtext | Markwon |
|---|---|---|---|---|---|
| Licence | BSD-2-Clause | Apache-2.0 | Apache-2.0 | Apache-2.0 | Apache-2.0 |
| Latest release | 0.32.0, 2026-11-01 | 0.7.18, 2026-10-15 | 0.46.0, 2026-10-13 | 1.0.0-alpha05, 2026-06-08 | 4.6.2, 2021-02-08 |
| Activity | push 2026-11-01 | commit 2026-11-16 | push 2026-11-15 | commit 2026-06-07 | commit 2021-03-15, 102 open issues |
| GFM | extensions: tables, strikethrough, autolink, task lists, alerts, footnotes | `GFMFlavourDescriptor` | "Full GFM" per README | tables, strikethrough, autolink | strikethrough, tables, others as plugins |
| Source positions | `includeSourceSpans(BLOCKS_AND_INLINES)` → line, column, input index, length | `ASTNode.startOffset` / `endOffset` | yes, through `ASTNode` | not exposed (assessment) | no |
| Android notes | 0.24–0.31 crash below API 30 without desugaring (`List.of`); fixed in 0.32.0, minSdk 24 | pure Kotlin JVM artifact | AAR minSdk 21 | minSdk 23; pulls coil-network-okhttp | View/Spannable, not Compose |
| F-Droid use | not verified | through mikepenz | Tasks.org (`-m3:0.46.0`) | not verified | Tasks.org (4.6.2) |
| Non-FOSS or network deps | none | none | core none; Coil optional | Coil + OkHttp | none in core |

- JetBrains `markdown` offsets refer to the input text. Normalising CRLF to LF shifts them.
- mikepenz offers `LazyMarkdownSuccess`, based on LazyColumn, for long documents.

### Q2 — "Open with" and share for `.md`

- **MIME mapping:** AOSP maps `text/markdown` to `md` and `markdown` from android-11.0.0_r1. The mapping is absent in Android 8 and 9. Android 10 was not determined.
- **What Android's Files app sends:** for "Open with", `ACTION_VIEW` with the document's MIME type and a read grant (plus write if the provider supports it). For share, `ACTION_SEND` with `EXTRA_STREAM` and a read grant only. Neither includes the persistable flag.
- **Persisting access:** only grants made with `FLAG_GRANT_PERSISTABLE_URI_PERMISSION` can be persisted, up to 512 per app.
- **What real apps declare:** Markor's VIEW/EDIT filter accepts the `content` and `file` schemes with `text/*`, `text/plain`, `text/plain+md`, `text/markdown`, `text/x-markdown` and `application/octet-stream`. MarkReader (GPL-3.0, on F-Droid since 2026-11-09) declares much the same for VIEW and SEND.
- **Pitfalls:** path attributes only apply when scheme and host are also set, so matching the `.md` extension with `pathPattern` fails for content URIs from Downloads (assessment). MIME and scheme matching is case-sensitive.
- **Assessment:** filter `ACTION_VIEW` and `ACTION_SEND` on `text/markdown`, `text/x-markdown` and `text/plain`, and consider `application/octet-stream` for Android 8–10. Read the text at once and keep a copy. Reopening the file later requires `ACTION_OPEN_DOCUMENT`.

### Q3 — Sharing into the agent's Android chat app

- No official Android documentation was found; the only official article covers iOS.
- User reports in anthropics/claude-code (anecdotal):
  - #27739 (closed as not planned): `com.anthropic.claude` accepts `ACTION_SEND` with `text/plain`, `image/png` through `EXTRA_STREAM`, and `ACTION_PROCESS_TEXT`. Some shared text is dropped.
  - #71954: attaching a `.md` through the remote session fails silently on OneUI 7.
  - #57882 (open): images are not sent in shared sessions.

### Q4 — Compose text selection

- **`SelectionState` version:** the class is public in foundation-android 1.12.0, 1.12.1 and 1.13.0-rc01, with no `ExperimentalFoundationApi` and with a `SelectionContainer(state, …)` overload. The reference page is right ("Added in 1.12.0"); the release-notes entry under 1.13.0-alpha01 is misleading. Latest stable: 1.12.1 (2026-09-09); 1.13.0-rc01 (2026-11-04).
- **What it exposes:**
  - `selectedTexts` and `getSelectableTexts()` (`List<AnnotatedString>`).
  - `select(TextRange)` in a global space across all Texts.
  - `selectAll`, `clear` and `extendSelectionByWord`.
  - The internal `Selection` with offsets is not public. Assessment: offsets can only be inferred by matching text, which is ambiguous when a substring repeats. In a LazyColumn, `selectAll` covers only composed items.
- **Custom menu item:** `Modifier.appendTextContextMenuComponents { item(key, label) { …; close() } }` and `filterTextContextMenuComponents` exist since 1.9.0, with no opt-in annotation. The new context menu is on by default on Android in 1.12.1. The official samples show only text fields; behaviour inside `SelectionContainer` is not demonstrated.
- **Fallback (TextView in AndroidView with a custom ActionMode):** no official documentation of conflicts with Compose scrolling (**unverified**).

### Q5 — F-Droid build requirements

- **Reproducible builds:** the F-Droid metadata uses `Binaries:` and `AllowedAPKSigningKeys`. F-Droid rebuilds from source and publishes the developer-signed APK only if the two match exactly; otherwise that version is skipped. Sign with `apksigner`.
- **Known reproducibility pitfalls:** baseline profiles, `coreLibraryDesugaring` (bug fixed in R8 3.0.69+), PNG crunching, timestamps, the VCS info AGP adds since 8.3.
- **Dependency metadata:** the scanner flags the block (`0x504B4453`) as "found extra signing block". Google encrypts this data with a Play signing key. Fix: `dependenciesInfo { includeInApk = false; includeInBundle = false }`.
- **Gradle wrapper:** the scanner removes `gradle-wrapper.jar`, `gradlew` and `gradlew.bat`, and F-Droid builds with `gradlew-fdroid`. No guidance was found on version catalogs.
- **Inclusion Policy:** FLOSS only; Play Services and Firebase forbidden; 100% FLOSS toolchain; binaries built from source or taken from trusted repositories. No minSdk or targetSdk rule. *Added 2026-11-29 by the producer:* the policy also asks for at least 3 months of active development, unless the app has proven users, its author maintains other apps on F-Droid, or it is made only for an event (Quality Control, point 6, read on f-droid.org on 2026-11-29); this summary did not include it (decisions.md 2026-11-29 — Gap detected: F-Droid asks for 3 months of active development before inclusion).
- **fastlane metadata:**
  - Path: `fastlane/metadata/android/<locale>/` at the repository root (the module root does not work).
  - Text files: `title.txt` (≤50 characters), `short_description.txt` (≤80), `full_description.txt` (≤4000), `changelogs/<versionCode>.txt` (≤500).
  - Images: `images/icon.png`, `featureGraphic.png`, `phoneScreenshots/`.
  - `en-US` is the fallback locale.
- **Current versions:** AGP 9.5.1 (2026-11-05); Kotlin 2.4.21 (2026-10-08; 2.5.0-RC 2026-11-11); Compose BOM 2026.09.00 (foundation 1.12.1, material3 1.4.0; 2026-09-09); Gradle 9.9.1 (2026-11-10).
- **INTERNET permission:** these AAR manifests were checked and none declares it: core 1.19.1, activity 1.13.0, lifecycle-process, profileinstaller, compose ui and ui-tooling 1.12.1, material3 1.4.0, navigation, datastore, startup, emoji2, documentfile and work-runtime 2.12.0. work-runtime declares `ACCESS_NETWORK_STATE`. To guarantee its absence, add `<uses-permission android:name="android.permission.INTERNET" tools:node="remove"/>` and check the manifest merger report.

### Q6 — GFM tables and code blocks in Compose

- mikepenz tables use a fixed width per cell, capped at a maximum, and scroll horizontally. Code blocks also scroll horizontally. Syntax highlighting is an optional module.

### Q7 — Anchoring comments to text

- **W3C Web Annotation Data Model selectors** (Recommendation, 2017-02-23):
  - `TextQuoteSelector`: `type`, `exact` (required), and `prefix` / `suffix` (optional, no set length).
  - `TextPositionSelector`: `start` and `end`, counted from 0 with `end` excluded.
  - Both count normalised text in Unicode code points.
- **Hypothesis re-anchoring** (client, BSD-2):
  1. It tries the position selector first; the position must reproduce `exact`.
  2. It then matches the quote, using the position as a hint: exact matches first, then fuzzy matches with `approx-string-match` (MIT, Myers' bit-parallel algorithm), allowing up to min(256, quote length / 2) errors.
  3. Candidates are scored with weights quote 50, prefix 20, suffix 20, position 2.
  4. Context: 32 characters on each side.
- **Java/Kotlin libraries:**
  - google/diff-match-patch (Apache-2.0): archived, last commit 2019-07-25, and `match_main` is limited to 32-character patterns.
  - java-diff-utils 4.18 (Apache-2.0, 2026-10-18): line-based.
  - Apache commons-text 1.15.0 (2025-12-07): `LevenshteinDistance` with a threshold.

## 3. Risks

- **Crash on older phones:** commonmark-java 0.24–0.31 crashes on API 26–29 without desugaring, and desugaring has a known reproducibility issue. Use 0.32.0 or later.
- **No lasting file access** from "Open with" or share: the app needs its own copy of the document text.
- **The route back to the agent** is undocumented; files and images through the remote session are reported to fail.
- **Position units:** a Java String index counts UTF-16 units, not code points, and CRLF normalisation shifts offsets. The export format must say which unit it uses.
- **F-Droid rejection** if the dependency metadata block is left in; baseline profiles may break reproducibility.
- **Selection offsets:** `SelectionState` gives text, not ranges, so a selection's source position must be inferred.

## 4. Unverified or uncertain

- MIME types reported by Chrome, Samsung and other download or file managers.
- Whether the agent's chat app accepts `.md` or `.json` through `EXTRA_STREAM`.
- Whether `appendTextContextMenuComponents` applies inside `SelectionContainer`.
- How TextView selection behaves inside Compose scrolling containers.
- Whether F-Droid apps use commonmark-java, compose-richtext or JetBrains `markdown` directly.
- Whether the commonmark tables extension provides block source spans (likely; worth a spike).
- When `text/markdown` entered Android 10.
- GitHub metadata for java-diff-utils, commons-text and approx-string-match (API rate limit reached); licences taken from LICENSE files, Maven and npm.

## 5. Sources

- https://github.com/commonmark/commonmark-java (README, CHANGELOG, releases); https://github.com/commonmark/commonmark-java/issues/457
- https://github.com/JetBrains/markdown
- https://github.com/mikepenz/multiplatform-markdown-renderer
- https://github.com/halilozercan/compose-richtext
- https://github.com/noties/Markwon
- https://repo1.maven.org/maven2/org/commonmark/commonmark/maven-metadata.xml; https://repo1.maven.org/maven2/org/jetbrains/markdown/maven-metadata.xml; https://repo1.maven.org/maven2/com/mikepenz/multiplatform-markdown-renderer-android/0.46.0/; https://repo1.maven.org/maven2/com/halilibo/compose-richtext/richtext-markdown-android/1.0.0-alpha05/; https://repo1.maven.org/maven2/io/noties/markwon/core/4.6.2/
- https://raw.githubusercontent.com/tasks/tasks/main/gradle/libs.versions.toml; https://f-droid.org/packages/org.tasks/
- https://f-droid.org/packages/com.markreader/; https://github.com/usamaiqb/mark-reader
- https://github.com/gsantner/markor/blob/master/app/src/main/AndroidManifest.xml
- https://android.googlesource.com/platform/external/mime-support/+/refs/tags/android-11.0.0_r1/mime.types
- https://android.googlesource.com/platform/packages/apps/DocumentsUI/
- https://android.googlesource.com/platform/frameworks/base/ (ContentResolver.java, UriGrantsManagerService.java)
- https://developer.android.com/guide/topics/manifest/data-element
- https://developer.android.com/training/data-storage/shared/documents-files
- https://developer.android.com/jetpack/androidx/releases/compose-foundation
- https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/selection/SelectionState
- https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/contextmenu/modifier/appendTextContextMenuComponents.modifier
- https://github.com/androidx/androidx/blob/androidx-main/compose/foundation/foundation/samples/src/main/java/androidx/compose/foundation/samples/ContextMenuSample.kt
- https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose
- https://developer.android.com/build/dependencies#dependency-info-play; https://developer.android.com/build/manage-manifests
- https://f-droid.org/docs/Reproducible_Builds/; https://f-droid.org/docs/Inclusion_Policy/; https://f-droid.org/docs/All_About_Descriptions_Graphics_and_Screenshots/
- https://gitlab.com/fdroid/fdroidserver/-/blob/master/fdroidserver/scanner.py; https://forum.f-droid.org/t/build-fails-with-found-extra-signing-block/29220
- https://github.com/JetBrains/kotlin/releases; https://services.gradle.org/versions/current
- https://github.com/anthropics/claude-code/issues/27739, /71954, /57882; https://claude.com/blog/android-app; https://support.claude.com/en/articles/10263469-using-claude-app-intents-shortcuts-and-widgets-on-ios
- https://www.w3.org/TR/annotation-model/
- https://github.com/hypothesis/client; https://registry.npmjs.org/approx-string-match
- https://github.com/google/diff-match-patch; https://repo1.maven.org/maven2/io/github/java-diff-utils/java-diff-utils/; https://repo1.maven.org/maven2/org/apache/commons/commons-text/
