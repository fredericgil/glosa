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
- **Decision:** the user is Product Owner; Claude is producer (process, coordination, drafting, delegation to subagents). The working norms learned in a previous project's phases 01–03 apply from the start (`CLAUDE.md`, "Working norms carried over from a previous project"). The PO talks to the session mainly from the Claude mobile app through Remote Control.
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
