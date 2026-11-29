# Methodology notes — Glosa

Learning log for the working model (PO + producer + subagents). One entry per phase retro or per notable learning. Format: what we tried / what worked / what didn't / what we change.

Learnings that prove useful here and in the previous project are candidates to be ported back to `sdd-template` (v3.0).

---

## 2026-11-17 — Setup: method carried over from a previous project

- **Tried:** the same method as a previous project: SDD template v2.1, PO + producer, `STATUS.md` and `BACKLOG.md` (private working files), `decisions.md`, retros here. The learnings from that project's retros (phases 01–03) were written into this project's `CLAUDE.md` header as "Working norms carried over", so they apply from day one instead of being learned again.
- **Agents:** `spec-reviewer` and `alternatives-researcher` copied unchanged from the previous project.
- **Channel:** the PO works through Remote Control from the Claude app on the phone.
- **Open:** how the PO reviews long documents from the phone through Remote Control. Starting point: send them in pieces in the chat, as in the previous project.

---

## 2026-11-18 — Kickoff: the usage question changed the product

- **Tried:** the PO's first input was a prompt written for a coding agent (questions → plan → repo → code). The producer mapped it onto the SDD phases and sent all the clarification questions in one message, as the PO asked, each with a recommended default.
- **Worked:** the "usage first" norm carried over from the previous project. Three short answers about real usage (questions 7–9) showed the real purpose: reviewing Claude's documents from the phone so Claude can read the comments. That narrows the MVP and puts the route back to Claude at the centre. Without that question, the spec would have described a general annotator.
- **Watch:** 30 questions in one phone message was long; the PO answered the three usage ones and left the rest to the producer's defaults, to iterate fast and get sooner a tool that itself speeds up review iterations. Next time, put the usage questions first and keep the technical ones until usage is clear.
- **Change:** ask about usage before anything else, in a short message of its own.

---

## 2026-11-18 — Brief + v0.1 spec to baseline in one day (streamlined Light profile)

- **Tried:** one-page Brief plus one spec per version instead of the separate Light documents; one spec-reviewer pass on both; questions to the PO as one numbered list with a default each.
- **Worked:** kickoff to baseline in a day. The PO answered nine questions with one reply from the phone. The spec-reviewer pass still paid off: it found 5 blockers that would have reached the code (missing anchor rules, wrong example offsets, unhandled shares).
- **Didn't:** hand-computed example offsets were off by one; a research report's claim about MRSF (0-based lines) was wrong and only the primary source caught it.
- **Change:** compute worked examples by script from a fixture file kept in the repo, and check any format rule a spec relies on against the primary text before review, not after.

---

## 2026-11-18 — v0.1 built, verified and in use the same day

- **Tried:** spike first, with written exit criteria (decisions.md — Selection approach decided in a spike); an emulator on the PC so the producer could test every build before sending it; phone checks sent to the PO as short numbered steps; a requirement-by-requirement walk over every Must before calling v0.1 done.
- **Worked:**
  - The spike retired the main risk in hours, and the JVM tests for E1–E7 passed before any UI existed.
  - Numbered phone checks came back as short numbered answers.
  - The emulator caught a leftover menu and a 1 MiB check before the PO saw them.
  - The Must walk found two defects the PO's happy-path tests could not show: M4 replaced at start, and table columns ignoring the font scale.
  - A PO request in the middle (file export) went research → one numbered proposal → "Ok" → decision and spec → code within the session.
- **Didn't:**
  - After the research message the PO looked for the feature in the app: the message did not say clearly that nothing was built yet.
  - An answer had to be interpreted: asked whether a comment could be limited to one block (one paragraph or list item), the PO described what the app did instead of saying yes or no. Stating the reading in the reply worked, but it was a guess.
  - The PO's first file test attached the original instead of the export; the two routes look alike from the chat.
  - Killing the emulator abruptly once lost its installed app.
- **Change:**
  - Research replies start by saying that nothing is built yet and that what follows is a proposal.
  - Run the Must walk before sending a release candidate, and keep `docs/verification/vX.Y_verification.md` as the release gate.
  - Shut emulators down with a normal power-off.

---

## 2026-11-23 — v0.2.0 retro (provisional, before the release)

- **Tried:** a public first version in five days: requirements split to one behaviour each, a release checklist apart from the spec, an independent spec review and an independent security review, and the PO's review of every public document, logged with fingerprints.
- **Worked:**
  - Glosa was used to review its own documents from v0.1 on: the PO's full reading of the v0.2.0 spec in Glosa gave 3 comments in 6,372 words, each located without a question.
  - Writing the security requirements and checking the code against them found three gaps before any tool ran, and the first run of the hostile-documents test found a fourth.
  - The source check found a wrong claim in a Brief at baseline: an earlier agent had reported two apps as having no passage comments.
  - The test "is this something the app does or has, or something we do?" settled every item when the spec and the release checklist were split.
  - Fingerprints in the review log, and a script that compares them before every push, make "the PO reviewed every published document" checkable.
- **Didn't:**
  - The v0.2.0 spec reached baseline four times in four days, and the spec reviewer ran after a baseline instead of before it.
  - A comment the PO sent partway through a reading was taken as the end of it, and a fix went into the spec while the PO was still reading.
  - The PO's quotes, first kept as evidence, had to be restated as facts across the records, and the final review still found two.
- **Change:**
  - Run the independent reviewer once, when scope is settled and before baseline.
  - Write the test before trusting a "must not crash" requirement.
  - Give an agent's "checked, nothing found" the same primary-source check as a figure.
  - Wait for the PO to say a reading is finished.
  - State the PO's decisions as facts from the first entry.

---

## 2026-11-29 — v0.2.0 postmortem (after the release)

- **Tried:** a postmortem written from the record (decisions, review log, commits), read by the PO in Glosa, then a dialogue on the PO's comments, one topic per message.
- **Worked:**
  - The GitHub release went out a day early, and the build reproduced three days ahead of plan.
  - The independent reviews found real defects, and the review log made the PO's reviews checkable.
  - Glosa kept reviewing its own documents: the postmortem's 21 comments were each located without a question.
- **Didn't:**
  - About 82,000 public words for about 2,000 lines of Kotlin. Most of the PO's time went to technical documents and to new versions of documents already read.
  - The v0.2 spec was reviewed 19 times and reached baseline 8 times; the release APK was signed 3 times; the history was rewritten 3 times.
  - Three external platforms surprised us on the day: F-Droid's 3-month rule, which moved the request to 2027 and left SC6 unmet; GitHub's silence on one's own issue; GitLab's account check before a fork's pipeline.
- **Change:** fourteen process changes for v0.3 (decisions.md 2026-11-29 — v0.2.0 postmortem: process changes for v0.3; `CLAUDE.md`, Process from v0.3): two layers of documents, freeze points with one signature, external steps tried at planning, records by weight, specialised agents with a developer pilot, a tracker, and indicators to check them in the v0.3 retro.
