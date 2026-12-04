# 01 — Project Brief — Glosa

**Status:** baseline 2026-11-21; how it got here is in the Document history at the end.\
**Reviewed by:** the PO, up to v0.2.0; the v0.3 changes by the producer, as its Document history says (decisions.md 2026-11-29 — v0.2.0 postmortem: process changes for v0.3, C8).\
**Profile:** Light, streamlined (`decisions.md` 2026-11-18). This Brief covers the whole product; from v0.3 the app is described in one spec, `docs/spec.md`, updated in place (v0.1 and v0.2.0 had one spec each, `docs/v0.1_spec.md` and `docs/v0.2_spec.md`).

**App name:** Glosa; the repository folder keeps the working name `md_editor` (decisions.md 2026-11-18 — App name: Glosa).

## 1. Problem

The PO works with an AI agent from the phone, through a remote session in the agent's chat app. The agent writes Markdown documents in the project repository: specs, plans, decision logs. Reviewing them from the phone is clumsy today:

- The PO has to read the file on the PC, or the agent sends it in pieces in the chat and the PO answers piece by piece. In a previous project the chat channel did not tell the agent which message a reply quoted, so the workaround was one piece per message.
- Pointing at one sentence means retyping or describing it, and the agent then has to search for it.

**Impact:** the PO reviews many documents a week across projects (2026-11-18). Both how many and how long are being measured:
- **Review volume (A1)** — at least 5 documents per week across projects. An assumption, measured from the SC2 tally (a private file; its rows go into the verification report without document names) until 2026-12-23, when it is reported as confirmed or not. The tally only counts reviews done in Glosa and reported to the producer, so it gives a lower bound.
- **Review effort** — measured on four reviews timed by the PO: two by chat, the way documents were reviewed before Glosa, and two in Glosa (decisions.md 2026-11-19 — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9), point 3). By chat, sent in pieces: the README, 1,406 words in about 19 minutes with 2 comments (about 13.5 minutes and 1.4 comments per 1,000 words), and the release checklist, 3,034 words in about 9 minutes with 1 comment (about 3 minutes and 0.3 comments per 1,000 words). In Glosa: the v0.2.0 spec, 6,372 words in about 20 minutes with 3 comments (about 3 minutes and 0.5 comments per 1,000 words), and the v0.1 verification report, 992 words in about 5 minutes with no comments. Four reviews of different documents are too few to compare the two ways; they give the order of magnitude, a few minutes per 1,000 words. The count of documents reviewed with Glosa planned for 2026-11-25 was not taken; review volume is measured by A1 above.

**Existing options** (`docs/research/alternatives_2026-11-18.md`, checked against primary sources in `docs/research/source_check_2026-11-19.md`):
- Of 9 Markdown readers and editors checked on F-Droid, 7 have no way to comment on passages. Two do, but their comments never leave the app as a file an agent can read, with source line and exact quote:
  - Readwide keeps notes and highlights with source line numbers, and exports them only inside a backup of the whole app;
  - LxReader comments on selected text and exports the comments with a percentage position.
  - One more, Brevier (on F-Droid since October 2026), says its notes go out as Markdown; it was not confirmed that this works on a local `.md` file.
- Free e-book readers that annotate `.md` either do not render it properly or locate the notes by page, chapter or percentage, not by source line.
- Tools that send comments back to an AI agent need a computer or a cloud service, plus the network:
  - Plannotator runs on the PC and reaches the phone over Tailscale or a trusted local network, with no login on the session;
  - the agent provider's own cloud documents with comments are closest to the need, but they are a commercial cloud service that needs an account.
- None of these both returns the comments in a file the agent can read without help and works on the reviewer's phone alone. They were considered and set aside (decisions.md 2026-11-18 — Build the app instead of using an existing review route), and the source check of 2026-11-19 did not change that.

## 2. Proposed solution

An Android app that renders a Markdown file, lets the reviewer select text and comment on it, and exports the comments so that the AI agent can find each passage in the source file without asking.

## 3. Context diagram

```
 AI agent session (PC, repo)
   │  sends the .md (file in the agent's chat app)
   ▼
 Agent's chat app (phone) ──download / "Open with"──► Glosa
                                                        │  reads the .md (SAF, read-only)
                                                        │  keeps a text copy + comments in app storage
                                                        ▼
 Agent's chat app, remote session ◄─export: copy/share──┘
   │
   ▼
 AI agent session reads the comments and edits the .md in the repo

 Glosa has no network access.

 From v0.2.0:
 GitHub releases, F-Droid ──install / update──► Glosa
 Glosa ──confirmed web or email link──► browser or email app (phone)
 GitHub repository: source code, documentation, issue tracker
```

## 4. Stakeholders

| Stakeholder | Relationship | Main interest |
|---|---|---|
| PO | Decides scope; first reviewer | Review the agent's documents from the phone in any project, pointing at passages by selection |
| AI agent (sessions on the PC) | Reads the exported comments | Exact location of every commented passage, with no follow-up question |
| Public users (from v0.2.0) | Install Glosa from GitHub or F-Droid | A free, offline way to review Markdown documents and send precise comments back |
| F-Droid maintainers | Build and publish the app | Builds that meet F-Droid's inclusion rules |
| Repository visitors (from v0.2.0) | Read the public repository, including possible employers or clients of the PO | Understand what Glosa does and judge the work behind it in a few minutes |

## 5. Users

| Role | Main goal |
|---|---|
| Reviewer — a person who reviews documents an AI agent writes, such as a PO or a functional analyst. Until v0.2.0 the PO is the only one (A2). | Comment on precise passages of a Markdown document on the phone and send the comments back to the agent |

## 6. Project goals

- **Point by selecting (G1)** — Pointing at a passage from the phone takes a selection, not a description.
- **Found from the export (G2)** — The AI agent finds every commented passage from the export alone.
- **Original untouched (G3)** — The reviewed file is never modified.
- **Fit for F-Droid (G4)** — The app stays free software with no network access and FOSS dependencies only, so it can be published on F-Droid. F-Droid's build scanner and reproducibility check run before the first public release (v0.2.0).
- **Any project (G5)** — The app serves reviews in any project where an AI agent writes the documents, not only this one.
- **Published (G6)** — Glosa is public: anyone can read its source code and documentation and install a signed release, first from GitHub, then from F-Droid (decisions.md 2026-11-19 — Public release: goal, channels and money).

## 7. Scope

**v0.1 — done on 2026-11-18** (decisions.md 2026-11-18 — v0.1 scope, target date and success criteria). One complete review loop:
- Open a `.md` from the file picker, or from another app through "Open with" or share.
- Show it rendered: CommonMark plus GitHub's extensions (tables, task lists, code blocks).
- Select text and comment on it; see, edit and delete comments, and jump from the list to a passage.
- Keep the comments on the phone, per document version, in the open MRSF v1.0 format (decisions.md 2026-11-18 — Comment storage format).
- Export the comments for the agent, either as text (file name, document fingerprint, line numbers, exact quote, comment) or as an annotated copy of the document (decisions.md 2026-11-18 — Export an annotated copy as a file).
- Light or dark theme following the system; interface in Spanish and English.
- Also: recent documents, "Delete all comments" and removing a document, plus the repository basics the PO asked for (README, LICENSE, CHANGELOG, Gradle version catalog, F-Droid metadata in Spanish and English).

**v0.2.0 — public release, published on 2026-11-29** (decisions.md 2026-11-19 — Public release; Release version v0.2.0; v0.2.0 app improvements). Spec: `docs/v0.2_spec.md`.
- *Publication:* the repository becomes public on GitHub, with signed releases; then the app goes to the F-Droid main repository; Google Play comes later. This takes a privacy pass of the repository, an exhaustive security audit before anything is published (decisions.md 2026-11-19 — Security audit before publication), a release key, F-Droid's checks, store texts and screenshots, and a README for visitors; each is an item of the release checklist (`docs/release_checklist.md`).
- *What a public first version needs* (UI/UX review, `docs/research/ux_review_2026-11-19.md`):
  - colours that match Glosa's palette everywhere, and standard icons;
  - a menu with Settings (theme and text size) and About (version, licence, source code, third-party licences, a way to report a problem);
  - a short hint on the empty home screen that explains the three steps: open, select text and comment, export;
  - destructive actions moved into menus, and a title on the comment list;
  - web and email links that open, after a confirmation, in the phone's browser or email app;
  - small polish (front matter, wide tables, the monochrome launcher icon) and a screen-reader (TalkBack) pass.

**v0.3 — comment better, spec at baseline 2026-12-01** (decisions.md 2026-11-30 — v0.3 scope: comment better; several rounds move to v0.4). Spec: `docs/spec.md`.
- *Selection as in other apps* — a new reading surface where the reviewer selects by dragging across paragraphs, table cells and code blocks, and comments on the selection from the selection menu.
- *Small improvements* — each document reopens where the reviewer left it; a Settings row opens Android's language setting for the app (Android 13 and later); a TalkBack label for each document's ⋮ button; three findings left open by the 2026-11-21 security review fixed (two low, one informational).
- *Updates* — Compose 1.13 and the Android build plugin 9.5.3.

**v0.4 — several rounds, planned** (same decision; not closed yet):
- *New versions* — a document is recognised as a new version of one the reviewer already has, by its file name with a confirmation, or through an explicit action.
- *Re-anchoring, with orphan comments* — when the agent updates a document, its comments move to the same passages in the new version. A comment whose passage is gone is kept as an orphan comment instead of being lost.
- *Mark a comment as resolved* — the comment stays visible but marked as done, so a review can be followed over several rounds.
- *Changes since the last round* — the passages changed since the commented version can be marked, with a switch in Settings.
- *Accessibility* — the TalkBack improvements found at the v0.3 code freeze, such as opening each link, spoken confirmations, headings and table cells with their row and column (decisions.md 2026-12-02 — v0.3 code freeze: the accessibility review; what fails a Must now, the rest in v0.4).

**Later** (no version assigned yet):
- *Highlight colours* — a colour per comment, for example to tell questions from requested changes.

**Out** (kept in the private backlog): a comments file next to the `.md`; sync, collaboration, editing, accounts, any network; a command for the AI agent that applies the comments.

## 8. Constraints, assumptions and risks

**Constraints**
- *Technical:* every non-negotiable in decisions.md 2026-11-18 — Non-negotiable constraints, listed there in full (licence, no telemetry, ads or accounts, no `INTERNET`, FOSS dependencies, Kotlin + Compose with minSdk 26, reproducible builds, SAF only and never `MANAGE_EXTERNAL_STORAGE`, the `.md` is never written).
- *Time:* v0.1 by 2026-11-25, met on 2026-11-18. v0.2.0 by 2026-11-30.
- *Budget:* none; free tools only. GitHub and F-Droid cost nothing; Google Play, after v0.2.0, has a one-off registration fee.
- *Organizational:* the PO is the only reviewer and tester and works mostly from the phone. An AI agent drafts the documents and writes the code under the PO's direction; the PO reviews and approves the documents (decisions.md 2026-11-19 — The PO reviews the documents before baseline).
- *Regulatory:* GPL-3.0-or-later and F-Droid's inclusion policy. The app carries the licence and copyright notice of every third-party library it includes, as their licences require for binary distribution. No personal data leaves the device (section 9).

**Assumptions**
- **Review volume (A1)** — at least 5 documents per week (section 1).
- **Single user (A2)** — only the PO uses the app until v0.2.0 is published (public release decided on 2026-11-19).
- **Document size (A3)** — documents are UTF-8 Markdown up to about 100 KB. The largest documents in a previous project are 26–38 KB.
- **Builds on the PC (A4)** — the agent builds the APK on the PC and sends it through its chat app; the PO installs it by sideloading. The Android SDK and JDK 21 are on the PC (checked 2026-11-18). Up to v0.1 the APK is signed with the PC's debug key; from v0.2.0, with a release key the PO keeps, the same for every channel (decisions.md 2026-11-19 — Release signing: one key for every channel, reproducible builds for F-Droid).
- **Export reaches the agent (A5)** — by copy and paste or by sharing into the remote session. Sharing the annotated copy as a file reached the session on the PO's phone (`docs/verification/v0.1_verification.md`, FR-29).
- **Documents reach the phone (A6)** — as files the agent sends in its chat app, which the PO opens with Glosa. Checked on 2026-11-18 with a test file.
- **Public users' phones (A7)** — from v0.2.0, public reviewers have Android 8.0 or later and install Glosa from GitHub releases or F-Droid.
- **Public users' documents (A8)** — public reviewers' documents reach the phone by any route (an agent's chat app, email, a file manager, a download), and Glosa opens them through "Open with", share or the file picker.
- **Public users' language (A9)** — the app is in Spanish and English only; on a phone set to another language it shows English. From v0.3, on Android 13 and later, the reviewer can choose Glosa's language in Android's own screen, reached from Settings (`docs/spec.md` FR-97).
- **Public users' reports (A10)** — reporting a problem needs a GitHub account, since Report a problem opens the issues page (backlog: Report a problem by email, without a GitHub account).

**Open risks**

| # | Risk | Mitigation |
|---|---|---|
| R4 | The agent's chat app changes how shared text or files arrive | Export is plain text; copy and paste always works |
| R5 | MRSF is a draft and may change | App data lives in `x_` fields; a migration is possible because each file states `mrsf_version` |
| R6 | Uninstalling, or changing the signing key, deletes all comments and copies. Installing v0.2.0 over v0.1 is such a key change | Comments are short-lived (exported every round): the PO exports pending comments before installing v0.2.0. One release key, created once by the PO, for every channel from then on (PD6) |
| R7 | F-Droid's rebuild does not match the developer-signed APK | One day of work to make the build reproducible (release checklist RC-02 defines it). If it still does not match, v0.2.0 is published on GitHub and the F-Droid request waits until it does. F-Droid never signs with its own key, because that could not be undone later (PD7) |
| R8 | F-Droid's inclusion review takes weeks: the last 100 new apps merged up to 2026-11-18 took a median of 45 days (interquartile range 25–70, maximum 251), and 497 requests were open on 2026-11-19, as measured from F-Droid's GitLab (`docs/research/source_check_2026-11-19.md`) | GitHub releases are available from day one; SC6 only requires the request to be submitted |
| R9 | From 2027 Google plans to require registered developers for installs on certified Android devices worldwide; F-Droid advises against registering. Not in force in Spain or the EU in 2026 (research Q4) | Decide before the global rollout (PD10); with one key for every channel, registering it would also cover the F-Droid copy |
| R10 | The release key is lost or leaked | Lost: no update with the same signature is possible on any channel, so the PO keeps copies in two places. Leaked: anyone could sign a fake update, so the passwords never pass through the chat or a file in the repository (decisions.md 2026-11-19 — Release signing) |
| R11 | The public issue tracker brings more questions or reports than one maintainer who works from the phone can answer | The README states that Glosa is maintained in spare time and has no response time; issues are answered in batches |
| R12 | From v0.2.0 strangers can open documents built to crash or freeze the app | The 1 MiB size limit (v0.1 FR-03); display limits beyond which the app shows a message instead of the document (v0.2.0 spec FR-66); the app must open them without a crash or a freeze (NFR-25), and the security audit tests them (release checklist RC-04) |
| R13 | Someone finds a security problem in Glosa and reports it in a public issue, before a fix exists | GitHub's private vulnerability reporting is switched on, and `SECURITY.md` explains how to use it (release checklist RC-08; decisions.md 2026-11-21 — spec-reviewer report of 2026-11-20: PO decisions, round 3 of 3) |

**Closed in v0.1:** R1 — no selection approach gives exact source positions (the spike succeeded: decisions.md 2026-11-18 — Selection approach: one read-only text field per block). R2 — the app's own renderer takes too long (delivered a week early). R3 — table cells have no source positions (table-cell comments work).

For v0.1, if the plan slipped, **the date held and scope gave way** (decisions.md 2026-11-18 — PO confirmations on the Brief and v0.1 spec). For v0.2.0 it is the other way round: **the date moves before the improvements or the security audit are cut**, because v0.2.0 is the first public impression and there is no external deadline (decisions.md 2026-11-19 — v0.2.0 release details).

## 9. Privacy consideration

Documents may contain project details. Each document and its comments stay on the phone. From v0.2.0 this holds for every user, not only the PO: Glosa collects nothing and sends nothing.
- **Stored:** the app reads the document through SAF and keeps, in its private storage, the comments plus a copy of the document's text. The copy is needed because a file opened through "Open with" grants no lasting access unless the sending app adds a persistable permission, which Android's own Files app does not (`docs/research/technical_2026-11-18.md`, Q2; checked in `docs/research/source_check_2026-11-19.md`). From v0.2.0, the settings (theme, text size) are stored there too, and from v0.3 each document version's reading position.
- **Retention:** copies and comments are kept until the reviewer removes the document in the app (FR-27) or uninstalls it. Uninstalling removes app storage.
- **Backup:** Android's automatic backup would copy app storage off the device, so it is disabled (PD5). The cost is that nothing can be recovered after a phone change.
- **Links (from v0.2.0):** when the reviewer confirms a web or email link, its address goes to the browser or email app; nothing else goes with it.
- **Export:** nothing leaves the device unless the reviewer exports it. "Copy" puts the export on the clipboard, where the keyboard app or a clipboard-sync service may read it; "Share" does not use the clipboard.

## 10. Success criteria

- **First full loop (SC1)** — Measures G1 and G2. By 2026-11-25 (v0.1 date), the PO completes the full loop on a real document from another project. The loop: receive the document, comment on at least 3 passages, export, paste into the agent's remote session. The agent then locates every commented passage in the repository file without asking. *Met on 2026-11-18, with the export shared into the session as an annotated copy instead of pasted (`docs/verification/v0.1_verification.md`).*
- **No clarifying questions (SC2)** — Measures G2. Of the comments exported between v0.1 installation and 2026-12-23, at most 1 in 20 needs a clarifying question.
  - A clarifying question means the agent asks which passage is meant, or acts on the wrong one.
  - After each review round, the PO tells the producer whether that happened, and the producer keeps the tally in a private file; the verification report gives its rows without document names.
  - If fewer than 20 comments are exported by then, the criterion is reported as not assessable.
- **Original never written (SC3)** — Measures G3. The reviewed file is never written. At every release a test compares the file's hash before and after a review session, and the app never requests write access to it.
- **Only allowed permissions (SC4)** — Measures G4. From v0.1 on, every release APK declares only the allowed permissions, with no `INTERNET` (`apkanalyzer manifest permissions`). Every dependency, transitive ones included, passes a build-time FOSS licence check.
- **Used across projects (SC5)** — Within 4 weeks after v0.1 is installed on the PO's phone, the PO has used the app to review documents in at least 2 projects other than this one (G5).
- **Published (SC6)** — By 2026-11-30, v0.2.0 is published as a signed release in the public GitHub repository, and the F-Droid inclusion request is submitted (G6).
- **F-Droid checks pass (SC7)** — Before the F-Droid inclusion request is submitted, F-Droid's scanner reports no warnings and F-Droid's rebuild matches the signed APK exactly (G4). Before the request, F-Droid's rebuild means `fdroid build` with the metadata file, run locally or in the CI of a fork of F-Droid's `fdroiddata` (release checklist RC-02).

## 11. Time horizon

Short iterations, as soon as possible. The reason: Glosa helps projects that work with an AI agent move forward, and that includes improving Glosa itself, so a usable MVP came first (PO, 2026-11-19). This Brief was reviewed with Glosa.
- **v0.1:** target 2026-11-25 (decisions.md 2026-11-18); delivered on 2026-11-18.
- **v0.2.0 (public release):** target 2026-11-30 (decisions.md 2026-11-19 — v0.2.0 release details); published on 2026-11-29.
- **v0.3:** target 2026-12-11 (decisions.md 2026-12-02 — v0.3 target date: 2026-12-11).

## 12. Pending decisions

- ~~**v0.1 scope (PD1)**~~ — resolved 2026-11-18 (decisions.md — v0.1 scope, target date and success criteria).
- ~~**v0.1 target date (PD2)**~~ — resolved 2026-11-18: 2026-11-25 (same entry).
- ~~**Text selection approach (PD3)**~~ — moved to the spike, before feature code (decisions.md 2026-11-18 — Selection approach decided in a spike).
- ~~**App name (PD4)**~~ — resolved 2026-11-18: **Glosa**; applicationId `io.github.fredericgil.glosa`, host GitHub (decisions.md — App name: Glosa).
- ~~**Android automatic backup (PD5)**~~ — resolved 2026-11-18: disabled (decisions.md — PO confirmations on the Brief and v0.1 spec).
- ~~**Release key and signing (PD6)**~~ — resolved 2026-11-19: one key for every channel, created and kept by the PO (decisions.md — Release signing: one key for every channel, reproducible builds for F-Droid).
- ~~**Reproducible builds for F-Droid (PD7)**~~ — resolved 2026-11-19: F-Droid publishes the developer-signed APK from a reproducible build; if the build does not reproduce, the F-Droid request waits (decisions.md — Revision of Release signing: no F-Droid signature).
- ~~**v0.2.0 date and success criteria (PD8)**~~ — resolved 2026-11-19: 2026-11-30, SC6 and SC7, with the other release details (decisions.md — v0.2.0 release details: name, donations, screenshots, README, date, success criteria).
- ~~**Publishing the commit history (PD9)**~~ — resolved 2026-11-19: published as it is; only commit messages were rewritten (session links and the names of other projects removed), with authorship, dates and content unchanged (decisions.md — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9)). Later, the content changed too: older file versions were rewritten on 2026-11-21 to remove other projects' names (decisions.md 2026-11-21 — Gap detected: older file versions in the history name other projects and the PO's phone), and the private working files were removed from the history on 2026-11-28 (decisions.md 2026-11-22 — Working files kept private). Authorship and dates stay unchanged.
- **Developer registration with Google (PD10)** — whether to register as a developer when Google's requirement reaches the PO's region (R9); decide before the global rollout.

## Document history

- **2026-12-03** — §7 Scope: accessibility added to v0.4, from decisions.md 2026-12-02 — v0.3 code freeze: the accessibility review; what fails a Must now, the rest in v0.4 (code-freeze coherence review). Reviewed by the producer against the PO's decision.
- **2026-12-02** — §11 Time horizon: the v0.3 target date, and the publication date of v0.2.0. Reviewed by the producer against the PO's decision.
- **2026-12-01** — the header, §7 (v0.3's spec at baseline), A9 (the Language row on Android 13 and later), §9 Stored (the reading position) and the wording of the security findings follow the v0.3 spec (`docs/spec.md`, baseline 2026-12-01; decisions.md 2026-12-01 — v0.3 spec freeze: the PO's answers on the reviews; Select all removed). Reviewed by the producer against the spec and the coherence-reviewer's report.
- **2026-11-30** — §7 Scope: v0.2.0 marked as published; v0.3 and v0.4 added from decisions.md 2026-11-30 — v0.3 scope: comment better; several rounds move to v0.4; resolved comments and re-anchoring move from "Later" to v0.4. Reviewed by the producer against the PO's decision.
- **2026-11-28** — §1 Review effort gives the results of the four timed reviews, and PD9 says the private working files were removed from the history (decisions.md 2026-11-19 — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9), point 3; 2026-11-22 — Working files kept private). Reviewed by the PO; no scope change.
- **2026-11-23** — editorial changes after the final review of the public documents (decisions.md 2026-11-23 — Final review of the public documents before publication): the impact line states a fact instead of quoting the PO, PD9 names the later history rewrites, SC1 says how it was met, and this history moved here from the header. Reviewed by the PO; no scope change.
- **Baseline 2026-11-21** — after the changes from the spec-reviewer report of 2026-11-20 (decisions.md 2026-11-21 — spec-reviewer report of 2026-11-20: PO decisions, rounds 1 to 3; Gap detected: hostile documents freeze or close the app (NFR-25)).
- **Baseline 2026-11-20** — after the revision opened 2026-11-19 (decisions.md 2026-11-19 — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9); 2026-11-20 — Revision closed: v0.2.0 spec baseline).
- **Baseline 2026-11-19** — after the PO's review round and the v0.2.0 scope (decisions.md 2026-11-19 — Baseline of the Brief and the v0.2.0 spec).
- **Baseline 2026-11-18** — the first (decisions.md 2026-11-18 — PO confirmations on the Brief and v0.1 spec).
