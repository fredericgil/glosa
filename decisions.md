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
- **Decision:** the user is Product Owner; Claude is producer (process, coordination, drafting, delegation to subagents). The working norms learned in phases 01–03 of a previous project apply from the start (`CLAUDE.md`, "Working norms carried over from a previous project"). The PO talks to the session mainly from the Claude mobile app through Remote Control.
- **Context:** the PO asked to use "the same methodology as [a previous project]" and to work from the phone (2026-11-17).
- **Alternatives discarded:** starting from the bare template — would repeat lessons already learned.
- **Consequences:** `STATUS.md` holds the producer's state; `docs/methodology_notes.md` records what changes in this second project.

---

### 2026-11-18 — Purpose and users: a phone review tool for documents written by Claude

- **Status:** active
- **Decision:** the app's first purpose is to let the PO read Markdown documents written by Claude (specs, plans, notes from Claude Code projects) on the phone and comment on them, so that Claude can read the comments and act on them. For now the only user is the PO. The PO wants a usable product fast and improves it in short iterations. The tool must work for any Claude Code project, not only this one.
- **Context:** PO's answers to kickoff questions 7–9 (2026-11-18): "de momento es solo para mí… iterar y tener un producto rápido"; "es para comentar documentos para ti… quiero usar la herramienta en otros proyectos de code". The documents reach the phone as downloads.
- **Alternatives discarded:** a general-purpose Markdown annotator for any reader from day one — the PO's initial request read that way, but the real need is narrower and sets the priorities.
- **Consequences:** the way comments get back to Claude (export format and route from the phone to a Claude session) becomes a core requirement, not an extra. Features that only matter for long-term annotation of changing files (re-anchoring, resolve state, colours) can move to later iterations if the PO agrees. A public F-Droid release stays the long-term target (non-negotiables entry).

---

### 2026-11-18 — Non-negotiable constraints

- **Status:** active
- **Decision:** as stated in the PO's request (`docs/inputs/2026-11-17_po_request.md`): free software under GPL-3.0-or-later, designed for F-Droid; no telemetry, analytics, ads or accounts; no `INTERNET` permission in the manifest; local-first; FOSS, F-Droid-compatible dependencies only (no Google Play Services, Firebase, etc.); Kotlin + Jetpack Compose, minSdk 26; reproducible builds (pinned versions, no hidden binaries); file access only through the Storage Access Framework (`ACTION_OPEN_DOCUMENT` / `ACTION_OPEN_DOCUMENT_TREE`, persistable URI permissions), never `MANAGE_EXTERNAL_STORAGE`. The `.md` file is never written.
- **Context:** set by the PO as non-negotiable in the initial request; no reasons given (optional to add later).
- **Alternatives discarded:** none considered — these frame every other decision.
- **Consequences:** no network-based route back to Claude; comments leave the app through Android's share/copy mechanisms or files only. Library choices are checked for licence and F-Droid compatibility.

---

### 2026-11-18 — Licences: GPL-3.0-or-later for code, CC BY 4.0 for documentation

- **Status:** active
- **Decision:** the source code is licensed GPL-3.0-or-later (`LICENSE`); the documentation (`docs/`, `decisions.md`, `README.md`) is licensed CC BY 4.0 (`docs/LICENSE`).
- **Context:** GPL is a PO non-negotiable; the template's rule for mixed projects licenses documentation under CC BY 4.0. Accepted as the producer's default (kickoff question 5).
- **Alternatives discarded:** GPL for everything — workable, but GPL fits software better than prose.
- **Consequences:** the initial MIT licence copied from a previous project is replaced before the first commit.

---

### 2026-11-18 — Comment storage: inside the app, out through export; sidecar next to the `.md` deferred

- **Status:** active
- **Decision:** the app keeps each document's comments in its own internal storage, in the versioned JSON format the PO asked for (`version` field). Comments reach Claude through an export (Android share sheet / copy, and save as a file). Writing a sidecar file next to the `.md` is deferred to the backlog.
- **Note (2026-11-18):** "save as a file" moved to a later version (v0.1 scope entry); the format became MRSF (Comment storage format entry).
- **Context:** the PO delegated the choice to the producer ("lo que creas que es mejor", 2026-11-18). The documents will be downloads on the phone; opening a single file (or receiving it through "Open with"/share) gives the app access to that file only, not to its folder, so the app cannot create a file beside it without asking for folder access. The comments' reader is Claude, not another app looking next to the `.md`.
- **Alternatives discarded:** sidecar beside the `.md` with folder access (`ACTION_OPEN_DOCUMENT_TREE`) — extra permission step for every download folder, and the file would still have to travel back to Claude; asking where to save a sidecar on the first comment of each file — one more dialog per document for no gain in the review loop.
- **Consequences:** changes item 4 of the PO's initial MVP list. The JSON format stays versioned so a sidecar mode can be added later without a new format. Comments survive closing the app.

---

### 2026-11-18 — Build the app instead of using an existing review route

- **Status:** active
- **Decision:** the PO's review need is met by building md_editor, not by an existing route.
- **Context:** before starting, the producer compared the ways the PO could already review Claude's documents from the phone. After the comparison the PO answered "Hagamos la app" (2026-11-18). No further reason was given; the choice is consistent with the non-negotiables (local, free software, no account, no network).
- **Alternatives discarded:** Claude Docs comments on claude.ai — closest to the need and available today, but cloud-hosted, not free software, needs the network, and the repo `.md` must be copied in both directions; GitHub pull request review in the GitHub app — line comments on raw Markdown, uncomfortable on a phone, needs a GitHub remote, public if the repo is public; editing a copy with a free Markdown editor (e.g. Markor) and writing `> PO:` notes — raw text without rendering, the whole file has to travel back; the chat, one piece per message as in a previous project — only works for documents that split well, clumsy for pointing at a sentence.
- **Consequences:** the existing routes stay available while the app is built. The app's value has to show against them: rendered reading, comments on the passage itself, and an export Claude can match without asking.
- **Confirmed:** 2026-11-18, after the alternatives research (`docs/research/alternatives_2026-11-18.md`) found Plannotator: free software that sends comments straight to Claude Code, reachable from the phone only over Tailscale, needs the PC and the network, no login. The PO kept the decision ("Todo ok").

---

### 2026-11-18 — Revision of Project profile: Light, streamlined

- **Status:** active
- **Decision:** the Light profile is reduced further. Documents: a one-page Brief for the whole product; then, for each version, one spec file (`docs/vX.Y_spec.md`) holding the user stories with Given/When/Then criteria, a requirements table (ID, EARS text, MoSCoW, verification), a data/format section when the version stores data, and flows or views only when they branch. The INVEST check is a short inline note on the stories that have an issue, not a full table. One `spec-reviewer` pass per spec before code. The glossary keeps only terms an outsider could misread. `decisions.md`, `BACKLOG.md` and the gap procedure stay as they are. Retro per version in `docs/methodology_notes.md`, 3–5 lines. Documentation commits at baseline; code commits small.
- **Context:** PO, 2026-11-18: "Agilicemos la documentación al máximo posible"; v0.1 "ASAP… quiero ser expeditivo esta vez". The tool is meant to speed up the PO's other projects.
- **Alternatives discarded:** Light as it was (Brief → stories → 03 → 06–09 for the whole product before any code) — too slow for the PO's goal; no spec at all, coding from the request — loses the spec-first step and the independent review, which in a previous project caught blockers nobody had seen (e.g. a success criterion the server's token lifetime made impossible).
- **Consequences:** less traceability (no full RTM, no separate data model or flow map). Gaps found during coding are handled with the template's gap procedure. If the product grows, the profile can be widened again with a new entry.

---

### 2026-11-18 — v0.1 includes exact text selection

- **Status:** active
- **Decision:** the first version lets the PO select exact text in the rendered document and comment on it. Commenting on a whole block is not the v0.1 approach.
- **Context:** the producer proposed block comments for v0.1 to keep the main technical risk out of the first version; the PO chose text selection (2026-11-18).
- **Alternatives discarded:** block comments in v0.1, text selection in v0.2 — faster and safer, but not what the PO wants to use.
- **Consequences:** the main technical risk (text selection over Compose and mapping it back to the source) is in v0.1. The first code step is a short spike on the selection approach. If the spike fails, the producer brings options back to the PO before changing scope.

---

### 2026-11-18 — v0.1 scope, target date and success criteria

- **Status:** active
- **Decision:** v0.1 covers the review loop:
  - open a `.md` from the file picker and from "Open with"/share;
  - render it (CommonMark + GFM);
  - select text and comment;
  - list comments to edit, delete and jump to the passage;
  - keep comments per document version;
  - export for Claude by copy or share;
  - light/dark following the system; UI in Spanish and English.

  The rest of the initial request moves to later versions: resolve, colours, re-anchoring and orphans, in-app text size, export to a file. Target date for v0.1: **2026-11-25**. The success criteria are SC1–SC5 in `docs/01_project_brief.md`.
- **Context:** the producer proposed the split, the date and the criteria (Brief PD1, PD2); the PO answered "Todo ok" (2026-11-18). Each review round works on a fresh version of the document, so re-anchoring and resolve are not needed for the first loop.
- **Alternatives discarded:** the full initial MVP list in v0.1 — re-anchoring and its orphan handling are the second hardest part after text selection, and they add nothing to the first review loop.
- **Consequences:** the Brief's scope and success criteria are no longer proposals; `docs/v0.1_spec.md` follows this scope.

---

### 2026-11-18 — Comment storage format: MRSF v1.0 (JSON form)

- **Status:** active
- **Decision:** md_editor stores each document's comments in the JSON form of the Markdown Review Sidecar Format (MRSF) v1.0. Comment fields used: `id`, `author`, `timestamp`, `text`, `resolved`, `selected_text`, `selected_text_hash`, `line`, `end_line`, `start_column`, `end_column`. App-specific data goes in `x_` fields, which MRSF reserves for tools and requires them to preserve. Those fields are: document fingerprint, line-ending normalisation, context before and after the quote, edit time and app version. Rules checked against the MRSF text in `docs/research/mrsf_check_2026-11-18.md`. This replaces the W3C-based format first drafted in `docs/v0.1_spec.md`; the `version` field the PO asked for is MRSF's `mrsf_version`.
- **Context:** the alternatives research found MRSF, an open draft format for review comments next to Markdown files. Tools for it already exist: a Claude Code skill, an MCP server, a CLI and a VS Code extension. It anchors to source positions and defines re-anchoring and orphans, which matches md_editor's design. The producer proposed aligning with it; the PO answered "Todo ok" (2026-11-18).
- **Alternatives discarded:** a format of md_editor's own using W3C Web Annotation selector names — workable, but no tool would read it.
- **Consequences:** a later "export as MRSF sidecar" lets other tools read the comments. MRSF is a draft, and its spec text has no stated licence (repository: MIT), so a future change to the spec may need a migration. Two deviations are recorded in the spec: `document` holds the file name as received, because the repository path is unknown on the phone; and positions refer to the text with line endings normalised to LF.

---

### 2026-11-18 — Selection approach decided in a spike

- **Status:** active
- **Decision:** the technical approach to text selection (Brief PD3) is chosen in a short spike before any feature code, not in the spec. The spike must:
  - reproduce the anchor examples E1–E7 of `docs/v0.1_spec.md` §3.2 on the device, table cell and code block included;
  - measure NFR-08;
  - end by 2026-11-20.
- **Context:** the requirements (US-05, FR-12/13/25/26, §3.2) describe behaviour that holds whichever approach wins. The research found no approach that is certain to give exact source positions (`docs/research/technical_2026-11-18.md`, Q4). spec-reviewer finding #3 asked for PD3 to be resolved or moved explicitly.
- **Alternatives discarded:** choosing an approach on paper now — the deciding facts (annotations kept by `SelectionState`, source spans for table cells) can only be learned by running code.
- **Consequences:** if the spike fails or runs late, the producer brings options to the PO. The fallback order is in the Brief's risks (R1, R3).

---

### 2026-11-18 — PO confirmations on the Brief and v0.1 spec

- **Status:** active
- **Decision:** the producer's defaults for the eight open product questions left by the spec-reviewer triage are confirmed:
  - **Renderer:** Glosa's own Compose renderer on commonmark-java, because only it exposes the rendered→source position map. Fallback: mikepenz multiplatform-markdown-renderer for layout (`docs/v0.1_spec.md` §6).
  - **Backup:** Android automatic backup is disabled (NFR-07, Brief PD5). Nothing is recoverable after a phone change.
  - **Quote rule:** `selected_text` is the minimal source substring covering the selection, markup inside it included (spec §3.2 rule 1).
  - **SC2 tally:** the PO reports after each review round whether Claude had to ask which passage was meant; the producer keeps `docs/verification/sc2_tally.md`; deadline 2026-12-23 (Brief §10).
  - **Remove a document** from recents, with its copy and comments, as a Should (FR-27, dialog D3).
  - **Date over scope:** if v0.1 slips, 2026-11-25 holds; Could and Should items go first, then table-cell comments become Should (Brief §8).
  - **Shared text without a file:** message M4, nothing stored (FR-24).
  - **Signing:** v0.1 is debug-signed on the PC with the keystore in `~/.config/.android/`, outside the repo; the PO creates and keeps the release key before the first public release (spec §6).
- **Context:** spec-reviewer (2026-11-18) left eight questions that change behaviour or scope. The producer sent them with a default each; the PO answered "Ok a todo" (2026-11-18). The same message carried the plan "with your answers I close the baseline, commit, create the Gradle project and start the selection spike"; the producer read "Ok a todo" as approval of that plan too, including baseline of both documents.
- **Alternatives discarded:** listed per question in the message to the PO: a ready-made renderer first; backup on; expanding the quote to whole inline elements; an in-app counter for SC2; scope holding over the date.
- **Consequences:** the "pending" boxes are removed; the Brief and `docs/v0.1_spec.md` reach baseline 2026-11-18.

---

### 2026-11-18 — App name: Glosa

- **Status:** active
- **Decision:** the app is called **Glosa**. applicationId `io.github.fredericgil.glosa`, hosted on GitHub. The repository folder and the tmux/Remote Control session keep the working name `md_editor`.
- **Context:** Brief PD4. "Glosa" is a note written in the margin to explain a text, in Spanish, and "gloss" is the same idea in English. The producer proposed it with Postil, Acota and Margen as alternatives; a web search found no app with those names (not exhaustive). The PO accepted with "Ok a todo" (2026-11-18).
- **Alternatives discarded:** Postil, Acota, Margen — less clear to an English reader or closer to existing words in other products; keeping `md_editor` — the app does not edit.
- **Consequences:** the applicationId cannot change once the app is on F-Droid. App strings, fastlane metadata, MRSF `x_app` and the export header use "Glosa". Renaming the folder is optional and would need the `md_editor` shell function and Remote Control session renamed too.

---

### 2026-11-18 — Selection approach: one read-only text field per block (spike result)

- **Status:** active
- **Decision:** text selection uses candidate 2 of `docs/v0.1_spec.md` §6: one read-only Compose `BasicTextField` per paragraph, heading, code block and table cell. The field exposes the exact selected range. Inline styles come in through a visual transformation with identity offsets, so the selected range is the rendered range, and the position map of `:core:markdown` turns it into the source range. "Comment" is added to the system selection menu (`appendTextContextMenuComponents`). Candidates 1 and 3 were not built.
- **Context:** decisions.md 2026-11-18 — Selection approach decided in a spike. Results on 2026-11-18, on an Android 16 emulator (API 36, 1080×2400), with the release build:
  - E1–E7 reproduced exactly by touch selection: line, end line, columns and `selected_text` all match §3.2, table cell (E6) and code block (E7) included;
  - selection handles, magnifier and menu (Copy, Select all, Comment) work; the keyboard never opens;
  - NFR-08: the 40 KB fixture (`docs/fixtures/perf_40k.md`) is shown in 61–94 ms (3 runs; limit 2 s);
  - the same E1–E7 run as JVM tests from the rendered side (`:core:markdown`) and the source side (`:core:anchoring`).
  
  Confirmed on the PO's phone the same day, with the spike APK (PO: "1. Funciona. 2. Funciona. 3. 77ms 4. Aparece"):
  - touch selection and the anchor panel work on the sample;
  - NFR-08: the 40 KB fixture is shown in 77 ms on the PO's phone;
  - Glosa appears in "Open with" for a `.md` received in the Claude app, which settles US-01's MIME doubt (T🟡).
- **Alternatives discarded:** `SelectionContainer` + `SelectionState` — gives the selected text, not its offsets, so it would need a search that fails on repeated words; `TextView` in `AndroidView` — exact too, but tables, theming and font scale would have to be rebuilt outside Compose. Not needed once candidate 2 met every exit criterion.
- **Consequences:** a selection cannot extend past one block, because each block is its own field. FR-25's condition therefore never happens, and FR-16 (Could) cannot be built on this approach; both go to the PO as a gap. Commonmark gives source positions in table cells, so risk R3 is retired.

---

### 2026-11-18 — Gap detected: a selection cannot span blocks

- **Status:** active
- **Decision:** classification (b) defer. FR-16 (commenting across blocks, Could) moves to Won't for v0.1. FR-25 now says the selection stays within one block, and message M1 is removed, since it can no longer appear. Spec updated: US-05, FR-16, FR-25, MoSCoW line, Won't table, messages.
- **Context:** with one read-only text field per block (decisions.md 2026-11-18 — Selection approach), a selection handle stops at the block's edge. The producer proposed the change with "accept" as default; the PO answered "Se selecciona un solo bloque" (2026-11-18), read by the producer as acceptance and stated as such in the reply.
- **Alternatives discarded:** keeping FR-16 as Could — it needs a different selection approach (one field per document or the app's own selection), which the spike showed is not needed for the review loop.
- **Consequences:** a passage that runs over two paragraphs takes two comments. Reconsider in a later version if that proves limiting.

---

### 2026-11-18 — Export an annotated copy as a file (in v0.1)

- **Status:** active
- **Decision:** v0.1 adds two Should export actions: **Share file** (Android share sheet, through a `FileProvider`) and **Save file** (system "create document" dialog). Both produce an annotated copy, `<name>.review.md`: the document text with each comment in CriticMarkup next to its passage, line numbers unchanged (`docs/v0.1_spec.md` §3.5, FR-29, FR-30). Copy and Share of the text export stay as they are. NFR-03 is reworded so that the only output stream to shared storage is a new file the PO creates.
- **Context:** after the first real round the PO asked to export the file with the comments. The producer researched it (`docs/research/export_file_2026-11-18.md`): a `.md` attached in the Remote Control chat from the PO's phone reaches the session intact (tested 2026-11-18), and no new permission is needed. The producer proposed annotated copy + share + save, in v0.1; the PO answered "Ok" (2026-11-18).
- **Alternatives discarded:** the MRSF sidecar as the exported file — it serves other MRSF tools, not the PO's reading (kept in the backlog); the text export saved as a file — no gain over pasting; waiting for v0.2 — small change, no new permission, and the PO wants it now.
- **Consequences:** "Export to a file" leaves the Won't table and the Brief's later versions. Both actions are Should, so they are the first to go if the date is at risk. Whether the Claude app accepts a shared file from Glosa (as opposed to its own attach button) is checked on the PO's phone; Save file + attach is the fallback.

---

### 2026-11-19 — Public release: goal, channels and money

- **Status:** active
- **Decision:**
  - **Goal:** visibility and portfolio, not income.
  - **Repository:** becomes public on GitHub as part of the PO's portfolio, after a privacy pass.
  - **Channels, in order:** GitHub (public repository and releases with the signed APK), then the F-Droid main repository; Google Play later. IzzyOnDroid is not planned.
  - **Money:** donations only (link in the README and the F-Droid metadata). No paid Play listing. Any form of monetisation that hurts visibility or the portfolio is dropped (PO's condition).
- **Context:** the PO asked to discuss publishing and monetising after v0.1.0; the producer sent channels, monetisation options, prerequisites and four questions with defaults. PO answers 2026-11-19: "Sobretodo busco visibilidad"; "Si, porque me interesaria explorar la posibilidad de incluir esto como mi porfolio"; "¿Que tal github y F-Droid oficial? Me gustaria acabar publicando en Play Store"; "Ok pero si afecta negativamente a mi visibilidad o porfolio no me importa prescindir de la monetizacion". The producer read the third answer as a proposal it agrees with, and the fourth as donations yes, paid Play listing no, by the PO's own condition; both readings stated in the reply.
- **Alternatives discarded:**
  - IzzyOnDroid first (the producer's default): faster than F-Droid, but GitHub releases already cover the wait and it is one channel less to maintain; can be added if the F-Droid review drags.
  - Paid Play listing: a price cuts installs, and selling on Play in the EU makes the developer a "trader" under the Digital Services Act, whose address and phone are shown on the listing (third-party guides, 2026-11-19; to check in Google's help before Play).
  - In-app purchases, ads, accounts: break the non-negotiables (decisions.md 2026-11-18 — Non-negotiable constraints).
- **Consequences:**
  - Release work needs a version spec scoped with the PO: privacy pass, release key, signing strategy, fastlane metadata and screenshots, F-Droid scanner and reproducible build, portfolio README. Brief A2 holds until that version ships.
  - Signing, to settle in that spec: with a reproducible build F-Droid ships the developer-signed APK, and Play App Signing accepts an uploaded key, so one key could serve all three channels and users could move between them.
  - Privacy pass, known items: the history quotes the PO, names two other projects of the PO and carries session links in every commit; commits already use the GitHub no-reply address, and the applicationId matches the PO's GitHub user.
  - Play, when it comes: one-off fee, identity verification, 12 testers for 14 days for new personal accounts, privacy policy, data safety form.
  - Donations: ask a tax adviser before enabling them.

### 2026-11-19 — Release version v0.2.0: publication plus minimal app improvements

- **Status:** active
- **Decision:** the release version is v0.2.0 and holds the publication work plus the minimal app improvements a public first version needs. Which improvements is decided after a UI/UX review of v0.1.0 that the producer runs and brings to the PO as proposals; the PO named a settings menu as an example.
- **Context:** first of five questions to scope the release spec (decisions.md 2026-11-19 — Public release). Options sent: (a) publication plus a minimal "About" screen (producer's default), (b) publication only, (c) publication plus one or two improvements. PO answer 2026-11-19: "C. Me gustaria revisar si falta algo minimo en la app (revision de ui y ux, añadir menu de ajustes, etc.)". Read as option (c), with the improvements chosen from a review instead of the existing candidate list.
- **Alternatives discarded:** (a) and (b): faster, but the PO wants the app reviewed for missing basics before strangers see it.
- **Consequences:** the release spec waits for the UI/UX review and the PO's choice of improvements; the other four scoping questions (history and privacy, release key, reproducible builds, minor details) can go in parallel. The review report goes to `docs/research/`.

### 2026-11-19 — v0.2.0 app improvements: all ten review proposals

- **Status:** active
- **Decision:** v0.2.0 includes the ten proposals of the UI/UX review (`docs/research/ux_review_2026-11-19.md`, F1–F10): (1) a full colour scheme in Glosa's palette; (2) standard icons in the top bar; (3) a ⋮ menu with Settings and About; (4) Settings with theme (system, light, dark) and document text size; (5) About with version, licence, source link and third-party licences, and later the donation link; (6) a three-step hint on the empty Home; (7) "Remove" and "Delete all" moved into menus, and a title on the comment list; (8) tappable links (FR-11); (9) small polish: front matter, a scroll cue on wide tables, a proper monochrome launcher icon; (10) a TalkBack pass (NFR-09). Mark as resolved, highlight colours, re-anchoring and the backlog items stay out (v0.3 candidates).
- **Context:** the producer sent F1–F10 with "Sí" as the default for each, an estimate (most under half a day, Settings about a day) and the question whether anything else is missing in daily use. PO answer 2026-11-19: "Todo ok". Read as all ten in and nothing else missing.
- **Alternatives discarded:** a smaller set (only colours, About and the menu): faster, but the PO asked for the missing basics to be covered before strangers see the app.
- **Consequences:** the v0.2.0 spec gets user stories and requirements for Settings, About, the first-run hint and tappable links; FR-11 moves from Could to Must; the in-app text size and theme choice move from Brief §7 "Later versions" into v0.2.0, so the Brief scope is updated when the spec is written. Settings are stored on the device only (no backup, no network), like everything else.

### 2026-11-19 — The PO reviews the documents before baseline

- **Status:** active
- **Decision:** the PO reads and comments on the documents themselves, in Glosa on the phone, before they reach baseline. Order: (1) a PO review round on the Brief (baseline 2026-11-18), whose comments the producer applies together with the v0.2.0 scope changes; (2) the v0.2.0 spec, read in full before baseline; (3) optionally a light pass on `docs/v0.1_spec.md`, whose findings feed v0.2.0. The 2026-11-18 baseline stays in the log as it happened.
- **Context:** the Brief and the v0.1 spec reached baseline on 2026-11-18 through the PO's "Ok a todo" to the open questions, read by the producer as approval of the baseline too (decisions.md 2026-11-18 — PO confirmations on the Brief and v0.1 spec). The spec-reviewer agent had read them; the PO had not. The producer proposed the review order above; PO answer 2026-11-19: "Si, pero revisare mas tarde. Te avisare".
- **Alternatives discarded:** keeping the "Ok a todo" baseline for v0.2.0 too: faster, but an answer to questions is not a reading of the document. Rewriting the record of the 2026-11-18 baseline: discarded, the log records what happened.
- **Consequences:** the Brief is frozen until the PO reports back (working norm "Freeze"). A "PO review" round is a new step before every baseline from v0.2.0 on; it is a candidate learning for `docs/methodology_notes.md` at the v0.2.0 retro. Question 2 of the release scoping (history and privacy) waits until after these review rounds.

### 2026-11-19 — PO review of the Brief: four documentation conventions

- **Status:** active
- **Decision:**
  - **Other projects:** no repository file names the PO's other projects or gives details of them. They appear only as "a previous project" or "another project", as cases and experience. This applies to every current file: past entries of this log (meaning unchanged; names inside quotes go in brackets), `CLAUDE.md`, notes, verification records and test fixtures. Names left in the commit history are settled with the history question of the release scoping.
  - **The PO's role:** the README gets a "My role" section that states exactly what the PO did (brought the method, wrote the initial request, decided scope with reasons, reviewed and approved the documents) and what the AI agent did under the PO's direction (drafting, code). The Brief's user role becomes "Reviewer": a person who reviews documents an AI agent writes, such as a PO or a functional analyst.
  - **IDs:** goals, assumptions, risks, success criteria and pending decisions keep their IDs, which other documents cite and which let a person or an AI cite without ambiguity. Each gets a short title in front ("**Single user (A2)** — …"), and they are listed in order.
  - **Provider:** product documents (Brief, specs, glossary, app texts, F-Droid metadata) speak of "the AI agent" and do not name the provider. The provider is named only in documents about the project: the README section on how it was built, `CLAUDE.md`, `docs/methodology_notes.md` and this log. Past entries of this log keep their wording, except for the names of other projects.
  - **Editorial, applied by the producer:** the Brief's scope section is rewritten in three blocks (v0.1 done, v0.2.0 in progress, later, each item with one sentence on what it is for); the time horizon gets the PO's reason for iterating fast.
- **Context:** the PO reviewed the Brief in Glosa on the phone (6 comments, 2026-11-19; all located without a clarifying question, `docs/verification/sc2_tally.md`). Comments: "No quiero que nombres otros proyectos… prefiero que no des detalles"; "Creo que puede ser aclaratorio anotar que ademas de actuar como PO actuo como analista funcional"; the scope paragraph "esta muy compactado"; "¿Hace falta esta numeracion?… quiero que sea documentacion optima tanto para humanos como maquinas o IA"; "No se si quiero que se hable de Claude o de IA sin detallar el proveedor"; and the reason for the time horizon: the tool helps AI projects progress, including its own improvement, so iterating fast to an MVP made sense. The producer proposed the four conventions with a default each, and stated how it read the provider comment; PO answer 2026-11-19: "Lo veo todo bien". Read as all four defaults accepted, the provider reading included.
- **Alternatives discarded:** names only out of the Brief (the comment asked for no names at all); the role stated in the Brief's impact line (that line is about review volume); dropping the IDs (other documents cite them); naming the provider in the Brief (the PO wants it only in project documents).
- **Consequences:** the Brief goes back to `review` and reaches baseline with the v0.2.0 spec, once the release questions it depends on are resolved (its new pending decisions PD6–PD9). Success criteria SC1 and SC2 are reworded provider-neutral with the same meaning. `docs/v0.1_spec.md` and the glossary get the same wording change, with no requirement changed. The README's "My role" section is written with the portfolio README in v0.2.0.

### 2026-11-19 — Brief A1 measured from the SC2 tally

- **Status:** active
- **Decision:** assumption A1 (at least 5 documents reviewed per week) is measured from `docs/verification/sc2_tally.md`, which already records every review round with its date and document. On 2026-12-23, when SC2 closes, the producer reports A1 as confirmed or not. The count is a lower bound: it only holds reviews done in Glosa and reported.
- **Context:** in the second Brief review round the PO asked whether A1 was being measured ("Lo estamos midiendo?"). It was not. The producer proposed the tally, at no extra effort, with leaving A1 unmeasured as the alternative; PO answer 2026-11-19: "Si".
- **Alternatives discarded:** leaving A1 unmeasured: it only supports the problem statement and the product exists, but a free measure is better than none.
- **Consequences:** the Brief's A1 and the tally's header say so; the 2026-12-23 SC2 report includes A1.

### 2026-11-19 — Release signing: one key for every channel, reproducible builds for F-Droid

- **Status:** ~~active~~ superseded in its fallback only — see 2026-11-19 — Revision of Release signing: no F-Droid signature. Who signs is revised too: see 2026-11-19 — PO decisions on the v0.2.0 spec review, point 2.
- **Decision:**
  - One release key signs every channel: GitHub releases, the F-Droid build and, later, Google Play (Play App Signing with the developer's uploaded key).
  - The PO creates the key in their own terminal, with a command the producer supplies; passwords never pass through the chat. The keystore stays outside the repository, with copies in two places (for example a password manager and an offline copy).
  - F-Droid publishes the developer-signed APK, which takes a reproducible build: F-Droid rebuilds from source and ships the signed APK only if the two match (F-Droid metadata `Binaries` and `AllowedAPKSigningKeys`, `docs/research/technical_2026-11-18.md` Q5).
  - Fallback: if the build does not reproduce after one day of work, F-Droid signs the app with its own key; the producer logs it as a gap and brings it to the PO.
- **Context:** questions 3 and 4 of the release scoping, merged because one depends on the other. Options sent: (a) one key for every channel, with reproducible builds (producer's default); (b) one key per channel, F-Droid and Google signing with their own. PO answer 2026-11-19: "A".
- **Alternatives discarded:** (b): simpler at first, but a user who changes channel has to uninstall and loses their comments. Keeping the PC's debug key: it is not meant for distribution.
- **Consequences:**
  - Installing v0.2.0 on the PO's phone needs an uninstall: comments, copies and recents are lost (backup is off, Brief R6). The PO exports pending comments first.
  - Losing the key blocks updates with the same signature on every channel, so the copies matter.
  - The build reads the signing data from a file outside version control (`keystore.properties` and keystores are already in `.gitignore`); the v0.2.0 spec states the key parameters, checked against Google's and F-Droid's requirements.
  - Brief PD6 and PD7 are resolved.

### 2026-11-19 — v0.2.0 release details: name, donations, screenshots, README, date, success criteria

- **Status:** active
- **Decision:**
  1. **Repository name on GitHub:** `glosa`, like the app and its applicationId. The local folder keeps `md_editor`.
  2. **Donations:** not in v0.2.0; added in a later version once a tax adviser confirms (decisions.md 2026-11-19 — Public release).
  3. **Screenshots** for F-Droid and GitHub: taken by the producer on the emulator with a made-up document; 4 per language (home with the three-step hint, document with comments, comment editor, export) plus one in dark mode.
  4. **README** in English: "My role" (what the PO did and what the AI agent did), "How it was built" (the only place that names the provider), the document table and the results against the success criteria.
  5. **Date:** v0.2.0 published on **2026-11-30**. If the plan slips, the date moves before the improvements are cut: it is the first public impression and there is no external deadline (the opposite of the v0.1 rule).
  6. **Success criteria:** SC6 — by 2026-11-30, v0.2.0 is published as a signed release in the public GitHub repository and the F-Droid inclusion request is submitted. SC7 — before that request is submitted, F-Droid's scanner reports no warnings and F-Droid's rebuild matches the signed APK exactly.
- **Context:** question 5 of the release scoping, sent as a numbered list with a default each. PO answer 2026-11-19: "1. Ok 2. Ok 3. Ok 4. Ok 5. Ok 6. Ok".
- **Alternatives discarded:** keeping `md_editor` as the repository name (the app does not edit); donations from day one (tax question open); the v0.1 rule "the date holds and scope gives way" (no external deadline, and v0.2.0 is what strangers see first).
- **Consequences:** Brief PD8 is resolved; SC6 and SC7 are added to the Brief; the v0.2.0 spec plans backwards from 2026-11-30.

### 2026-11-19 — Security audit before publication

- **Status:** active
- **Decision:** before the repository becomes public and before the first release, the project goes through an exhaustive security audit. It is a release gate in the v0.2.0 spec: nothing is published until its findings are fixed or accepted by the PO with a reason. Its scope is proposed by the producer and settled in the v0.2.0 spec, which the PO reads in full.
- **Context:** PO, 2026-11-19, with the answers to question 5: "Antes de publicar necesitaremos hacer una auditoria de seguridad exhaustiva".
- **Alternatives discarded:** none raised; publishing without an audit is ruled out by the PO.
- **Consequences:** the audit adds work before 2026-11-30; by the date rule above, the date moves rather than the audit being cut. A professional external audit is outside the budget (none), so the audit uses free tools, the producer and an independent reviewer agent.

### 2026-11-19 — The PO reviews every v0.2.0 document

- **Status:** ~~active~~ superseded — see 2026-11-19 — Revision of The PO reviews every v0.2.0 document
- **Decision:** the PO reviews every document v0.2.0 produces or changes before it is final or published, not only the spec: the v0.2.0 spec, the Brief, the glossary, the README, the store texts (fastlane), the CHANGELOG, the security audit report and the verification report. The producer sends each one when it is ready, one at a time. From v0.1, the spec (optional light pass, decisions.md 2026-11-19 — The PO reviews the documents before baseline) and the v0.1 verification report are offered too.
- **Context:** PO, 2026-11-19: "Voy a querer revisar todos los documentos de la v2. ¿Tengo documentos pendientes de revisar de la v1?"
- **Alternatives discarded:** reviewing only the spec and the Brief (the earlier decision): the README, store texts and reports are what the public reads first.
- **Consequences:** review rounds are added to the release order (spec §6.1); a document is frozen while the PO reads it. Internal or supporting files (`decisions.md`, `STATUS.md`, `BACKLOG.md`, `docs/methodology_notes.md`, `docs/research/`) are not reviewed as documents; the privacy pass (NFR-17) covers them.

### 2026-11-19 — Revision of The PO reviews every v0.2.0 document

- **Status:** active
- **Decision:** the earlier entry of the same day is revised: the PO reviews **every document that becomes public**, not only those v0.2.0 produces or changes. That includes the files the earlier entry left to the privacy pass (`decisions.md`, `STATUS.md`, `BACKLOG.md`, `docs/methodology_notes.md`, `docs/research/`, `CLAUDE.md`, agent definitions, test fixtures, store texts). The producer keeps track so that none is missed, and nothing is published until every public document has been reviewed in the version that gets published. How to track it and how to reduce the volume are proposals to the PO (same day).
- **Context:** PO, 2026-11-19, right after the earlier entry: "Voy a querer revisar todo documento que se haga publico por lo que asegurate que los repaso todos ¿ok?".
- **Alternatives discarded:** leaving internal files to the privacy pass (the earlier entry): the PO wants to read everything the public will see.
- **Consequences:** a release gate is added to the v0.2.0 spec (NFR-24). Files that change often (`decisions.md`, `STATUS.md`) are reviewed last, just before publication. Source code and standard licence texts are not documents in this sense (producer's reading, stated to the PO).

### 2026-11-19 — Revision of Release signing: no F-Droid signature

- **Status:** active
- **Decision:** the entry "Release signing: one key for every channel, reproducible builds for F-Droid" stands, except for its fallback, which is reverted. F-Droid never signs Glosa with its own key. If the build does not reproduce after one day of work, v0.2.0 is published on GitHub anyway; the F-Droid inclusion request waits until the build reproduces. The producer logs that as a gap and keeps working on reproducibility in a v0.2.x.
- **Context:** the release research (`docs/research/release_2026-11-19.md` Q3) found that F-Droid's merge-request template warns that an app F-Droid has signed with its own key cannot move to the developer's key later. The fallback would have been permanent: F-Droid users could never move to the GitHub or Play builds without uninstalling and losing their comments. The producer explained this to the PO in plain terms and proposed delaying the F-Droid request instead; PO answer 2026-11-19: "Todo ok".
- **Alternatives discarded:** keeping the fallback: Glosa reaches F-Droid sooner, but the one-key rule breaks for good.
- **Consequences:**
  - Only the F-Droid request can slip; the GitHub release keeps the date rule of decisions.md 2026-11-19 — v0.2.0 release details. If it slips past 2026-11-30, SC6 is not met on time and the v0.2.0 verification report says so; SC6 is not reworded.
  - Brief R7 and PD7, and the v0.2.0 spec (US-16, US-17, release step 10) are updated.

### 2026-11-19 — PO review of public documents: phone copies, review log, volume

- **Status:** active
- **Decision:**
  - **Phone copies:** files keep their names in the repository. The copy the producer sends to the PO's phone gets the prefix `glosa_` (for example `glosa_v0.1_spec.md`), so files from different projects do not mix in the phone's downloads. The content is identical, so the fingerprint in Glosa's export matches the repository file; the producer ignores the prefix when reading an export.
  - **Review log:** `docs/verification/document_reviews.md`, public, one row per review: date, file, the fingerprint the PO reviewed (the `sha256` in Glosa's export), number of comments and how the review was done. Before publication, a script compares each public document with its latest row; if the file changed after the review, the producer sends it to the PO again. When the producer applies a PO comment and shows the new text in the chat, and the PO approves it, that counts as a review of the change: a row with the new fingerprint and "change shown in chat" (producer's reading, stated to the PO). The PO can ask for a full re-read instead.
  - **Less to read:** `docs/fixtures/perf_40k.md`, built from copies of old documents, is replaced with made-up text, so it needs no review beyond its header line. In `CLAUDE.md` the PO reviews the project section at the top; the rest is the PO's own SDD template, unmodified. `decisions.md` and `STATUS.md` change every day, so they are reviewed last, just before publication.
- **Context:** PO, 2026-11-19: "No se si vale la pena poner el proyecto en los nombres de los ficheros. Al fin y al cabo me los descargo en el movil y se pueden mezclar ficheros de distintos proyectos" and "asegurate que los repaso todos". The producer proposed the three points above; PO answer 2026-11-19: "Todo ok".
- **Alternatives discarded:** renaming the files in the repository: it breaks many cross-references, and inside the repository the folder already names the project. A private checklist: it would not show the review publicly and would not catch a change made after the review.
- **Consequences:**
  - NFR-24's verification method is the review log and the script, built in v0.2.0.
  - The v0.1 performance result (NFR-08, 61–94 ms) was measured on the old fixture; the v0.2.0 regression run measures the new one.
  - The prefix for phone copies is a candidate learning for the method (`docs/methodology_notes.md`), since other projects can do the same.

### 2026-11-19 — PO decisions on the v0.2.0 spec review

- **Status:** active
- **Decision:** the producer's defaults for the ten questions left by the spec-reviewer triage of the v0.2.0 spec and the Brief are confirmed:
  1. **Commit history (Brief PD9):** deferred. It is decided after baseline and before the security audit, so that the audit checks the history that gets published; the release order moves that step before the audit. NFR-17 gets a pass criterion for each option.
  2. **Who signs:** the producer builds the release APK unsigned; the PO signs it in their own terminal with `apksigner` from build-tools 34, through a script that asks for the passwords. No file stores them, and the build has no signing settings.
  3. **Third-party licences (FR-37):** Should → Must, with each library's copyright notice, because the BSD-2-Clause and MIT licences of commonmark-java and autolink-java require the notice in binary distributions.
  4. **Review log rules (NFR-24):** a document read without comments is logged with the fingerprint of the copy the producer sent, once the PO says "read, no comments" in the chat (Glosa cannot export without comments, v0.1 FR-23). The log itself is exempt from the comparison; the PO reads it in the last round, and later rows are shown in the chat. Documents finished at the gate (verification report, audit report, README results) get their last change shown in the chat. "Public document" covers every published file except source code and standard licence texts: Markdown files, store texts, screenshots and the store icon (images are sent to the PO in the chat). After publication, only reviewed content is pushed to GitHub; in practice, one push per version.
  5. **Date over Shoulds:** the date moves before any improvement is cut; a Should is cut only if the PO decides it.
  6. **Calendar:** the release order gets target dates from 2026-11-20 to 2026-11-30. The PO's reading of every public document runs alongside, 30–40 minutes a day.
  7. **Links:** dialog D4 before every link; only `http`, `https` and `mailto` are opened; for `mailto` only the address is passed and every other part (subject, body, attachments, copies) is dropped; D4 shows a host with non-ASCII letters in its ASCII form (`xn--…`) and makes invisible or direction-changing characters visible; links go only to apps that declare they can browse (`CATEGORY_BROWSABLE`).
  8. **Audit additions:** hostile documents (very deep nesting, huge tables, very long lines, many links) must not crash or freeze the app; Gradle dependency verification with SHA-256 checksums is switched on.
  9. **Small behaviour:** the privacy statement adds "unless you export or share them"; the in-app text size applies to the document, the comment list and the comment editor, not to bars, menus or dialogs; with no comments, the comment list has no ⋮ menu. The cold-start flash of the phone's theme (spec §7) is accepted.
  10. **Provider and goals:** the provider is named only in the four project documents (decisions.md 2026-11-19 — PO review of the Brief: four documentation conventions); verification and research records become provider-neutral too, keeping source URLs, quoted identifiers and the names of third-party products (producer's reading, stated to the PO). File names and paths (`CLAUDE.md`, `.claude/`) stay. The Brief gets a goal G6, Published, measured by SC6.
  
  The product choices the spec already made are confirmed with this entry: D4 on every link and the `http`/`https`/`mailto` allow-list (point 7); FR-08, FR-21, FR-27, FR-28 (as changed) and NFR-23 as Shoulds; the security audit scope of NFR-16, which the PO accepted on 2026-11-19 ("Me vale").
- **Context:** spec-reviewer (2026-11-19) reported 44 findings on the v0.2.0 spec and the Brief, 5 of them blockers. The producer applied the editorial ones and sent ten questions with a default each. PO answer 2026-11-19: "Ok" to each, and to the calendar "Me encaja. Lo tengo que leer todo" (read as: the calendar is accepted and the PO reads every public document, with no further reduction).
- **Alternatives discarded:** listed per question in the message to the PO: deciding PD9 before baseline; the PO running the signed build, or the agent's build reading a password file; FR-37 left as a Should; a one-word comment to make zero-comment reviews exportable; Shoulds moving to a v0.2.1; moving the date now; links without confirmation; leaving the provider in the records.
- **Consequences:**
  - The Brief and the v0.2.0 spec are updated (PD9 note, G6, R12, regulatory constraint; NFR-13, NFR-16, NFR-17, NFR-24, FR-11, FR-33, FR-37, FR-40, texts AB1 and D4, release order with dates). MoSCoW becomes 27 Must, 5 Should of 32.
  - "Release signing": its consequence that the build reads signing data from a file no longer applies.
  - The spec and the Brief then go to the PO for a full reading before baseline.

### 2026-11-19 — Baseline of the Brief and the v0.2.0 spec

- **Status:** active
- **Decision:** the Brief and `docs/v0.2_spec.md` reach baseline on 2026-11-19, a day ahead of the calendar (spec §6.1 step 1).
- **Context:** after the spec-reviewer triage and the PO's answers (decisions.md 2026-11-19 — PO decisions on the v0.2.0 spec review), the producer sent both documents to the PO's phone with a summary of what had changed. PO answer 2026-11-19: "No veo mucho cambio sobre lo que ya te he comentado. Te diria leido sin comentarios". Read as: both documents read, no comments, baseline approved; the producer stated this reading to the PO. The review log (`docs/verification/document_reviews.md`) records the answer word for word.
- **Alternatives discarded:** waiting for 2026-11-20 as planned: nothing was left to change.
- **Consequences:** both documents are frozen; changes from now on follow the gap procedure of `CLAUDE.md`. The work moves to the app changes (spec §6.1 step 2). The pending work is committed now, as the PO asked (commit at the v0.2.0 spec baseline).

### 2026-11-19 — Gap detected: message ID M5 is already used by the code

- **Status:** active
- **Decision:** classification (a), the spec was wrong. The v0.2.0 spec goes back to messages M6 (only web and email links) and M7 (no app can open the link), and its texts table lists M5 as the v0.1 message for a comment file saved by a newer version of Glosa. In the same edit, the Spanish step text ST1 says "archivo", like the "Abrir archivo" button it refers to.
- **Context:** the spec-reviewer triage renumbered M6 and M7 to M5 and M6 because no document defines M5. Starting the app changes, the producer found that the v0.1 code names that newer-version error `msg_m5` (v0.1 spec §3.3 calls it "an error" without an ID). The renumbering would have given M5 two meanings.
- **Alternatives discarded:** renaming the string in the code: the spec should describe the existing message, not hide it.
- **Consequences:** the change is shown to the PO in the chat and logged in the review log with the new fingerprint (NFR-24).
