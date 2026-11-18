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
- Export as a file: an annotated copy of the document with the comments inline, shared or saved (decisions.md 2026-11-18 — Export an annotated copy as a file).
- Light/dark theme following the system. UI in Spanish and English.
- Spec-level Should items: recent documents, "Delete all comments", removing a document (`docs/v0.1_spec.md`).
- **Repository deliverables** (PO request, 2026-11-17): README, LICENSE, CHANGELOG, Gradle version catalog, fastlane metadata in es/en.

**Later versions (from the PO's initial request, after v0.1):** mark as resolved; highlight colours; re-anchoring when the file changed, with orphan comments; in-app text size (the system font scale applies from v0.1). Export to a file moved into v0.1 on 2026-11-18.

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
