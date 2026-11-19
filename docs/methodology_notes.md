# Methodology notes — md_editor

Learning log for the working model (PO + producer + subagents), second project after a previous one. One entry per phase retro or per notable learning. Format: what we tried / what worked / what didn't / what we change.

Learnings that prove useful in both projects are candidates to be ported back to `sdd-template` (v3.0).

---

## 2026-11-17 — Setup: method carried over from a previous project

- **Tried:** starting a second project with the same method: SDD template v2.1, PO + producer, `STATUS.md`, `BACKLOG.md`, `decisions.md`, retros here. The learnings from the previous project's retros (phases 01–03) were written into this project's `CLAUDE.md` header as "Working norms carried over", so they apply from day one instead of being learned again.
- **Agents:** `spec-reviewer` and `alternatives-researcher` copied unchanged from the previous project.
- **Different from the previous project:** the mobile channel is Remote Control only (Claude app, session `md_editor`), started by the `md_editor` shell function in a tmux session, as in another of the PO's projects. No Telegram: one bot serves one session at a time, and the bot belongs to the previous project.
- **Open:** how the PO reviews long documents from the phone through Remote Control. Starting point: send them in pieces in the chat (worked over Telegram in the previous project's phase 02).

---

## 2026-11-18 — Kickoff: the usage question changed the product

- **Tried:** the PO's first input was a prompt written for a coding agent (questions → plan → repo → code). The producer mapped it onto the SDD phases and sent all the clarification questions in one message, as the PO asked, each with a recommended default.
- **Worked:** the "usage first" norm carried over from the previous project. Three short answers about real usage (questions 7–9) showed the real purpose: reviewing Claude's documents from the phone so Claude can read the comments. That narrows the MVP and puts the route back to Claude at the centre. Without that question, the spec would have described a general annotator.
- **Watch:** 30 questions in one phone message was long; the PO answered the three usage ones and delegated the rest ("¿podemos decidir e iterar rápido?"). Next time, put the usage questions first and keep the technical ones until usage is clear.
- **Change:** ask about usage before anything else, in a short message of its own.

---

## 2026-11-18 — Brief + v0.1 spec to baseline in one day (streamlined Light profile)

- **Tried:** one-page Brief plus one spec per version instead of the separate Light documents; one spec-reviewer pass on both; questions to the PO as one numbered list with a default each.
- **Worked:** kickoff to baseline in a day. The PO answered nine questions with "Ok a todo" from the phone. The spec-reviewer pass still paid off: it found 5 blockers that would have reached the code (missing anchor rules, wrong example offsets, unhandled shares).
- **Didn't:** hand-computed example offsets were off by one; a research report's claim about MRSF (0-based lines) was wrong and only the primary source caught it.
- **Change:** compute worked examples by script from a fixture file kept in the repo, and check any format rule a spec relies on against the primary text before review, not after.

---

## 2026-11-18 — v0.1 built, verified and in use the same day

- **Tried:** spike first, with written exit criteria (decisions.md — Selection approach decided in a spike); an emulator on the PC so the producer could test every build before sending it; phone checks sent to the PO as short numbered steps; a requirement-by-requirement walk over every Must before calling v0.1 done.
- **Worked:**
  - The spike retired the main risk in hours, and the JVM tests for E1–E7 passed before any UI existed.
  - Numbered phone checks came back as numbered answers ("1. Funciona. 2. Funciona. 3. 77ms 4. Aparece").
  - The emulator caught a leftover menu and a 1 MiB check before the PO saw them.
  - The Must walk found two defects the PO's happy-path tests could not show: M4 replaced at start, and table columns ignoring the font scale.
  - A PO request in the middle (file export) went research → one numbered proposal → "Ok" → decision and spec → code within the session.
- **Didn't:**
  - After the research message the PO looked for the feature in the app ("¿cómo se exporta? En el último APK no se puede guardar"): the message did not say clearly that nothing was built yet.
  - An answer had to be interpreted ("Se selecciona un solo bloque"); stating the reading in the reply worked, but it was a guess.
  - The PO's first file test attached the original instead of the export; the two routes look alike from the chat.
  - Killing the emulator abruptly once lost its installed app.
- **Change:**
  - Research replies start with "no está programado; esto es lo que propongo".
  - Run the Must walk before sending a release candidate, and keep `docs/verification/vX.Y_verification.md` as the release gate.
  - Shut emulators down with a normal power-off.
