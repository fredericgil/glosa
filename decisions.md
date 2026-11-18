# Decision log — md_editor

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

- **Status:** active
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
- **Context:** the PO delegated the choice to the producer ("lo que creas que es mejor", 2026-11-18). The documents will be downloads on the phone; opening a single file (or receiving it through "Open with"/share) gives the app access to that file only, not to its folder, so the app cannot create a file beside it without asking for folder access. The comments' reader is Claude, not another app looking next to the `.md`.
- **Alternatives discarded:** sidecar beside the `.md` with folder access (`ACTION_OPEN_DOCUMENT_TREE`) — extra permission step for every download folder, and the file would still have to travel back to Claude; asking where to save a sidecar on the first comment of each file — one more dialog per document for no gain in the review loop.
- **Consequences:** changes item 4 of the PO's initial MVP list. The JSON format stays versioned so a sidecar mode can be added later without a new format. Comments survive closing the app.
