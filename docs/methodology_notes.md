# Methodology notes — md_editor

Learning log for the working model (PO + producer + subagents), second project after a previous project. One entry per phase retro or per notable learning. Format: what we tried / what worked / what didn't / what we change.

Learnings that prove useful in both projects are candidates to be ported back to `sdd-template` (v3.0).

---

## 2026-11-17 — Setup: method carried over from a previous project

- **Tried:** starting a second project with the same method: SDD template v2.1, PO + producer, `STATUS.md`, `BACKLOG.md`, `decisions.md`, retros here. The learnings from a previous project's retros (phases 01–03) were written into this project's `CLAUDE.md` header as "Working norms carried over", so they apply from day one instead of being learned again.
- **Agents:** `spec-reviewer` and `alternatives-researcher` copied unchanged from a previous project.
- **Different from a previous project:** the mobile channel is Remote Control only (Claude app, session `md_editor`), started by the `md_editor` shell function in a tmux session, like another project. No Telegram: one bot serves one session at a time, and the bot is a previous project's.
- **Open:** how the PO reviews long documents from the phone through Remote Control. Starting point: send them in pieces in the chat (worked over Telegram in a previous project's phase 02).

---

## 2026-11-18 — Kickoff: the usage question changed the product

- **Tried:** the PO's first input was a prompt written for a coding agent (questions → plan → repo → code). The producer mapped it onto the SDD phases and sent all the clarification questions in one message, as the PO asked, each with a recommended default.
- **Worked:** the "usage first" norm carried over from a previous project. Three short answers about real usage (questions 7–9) showed the real purpose: reviewing Claude's documents from the phone so Claude can read the comments. That narrows the MVP and puts the route back to Claude at the centre. Without that question, the spec would have described a general annotator.
- **Watch:** 30 questions in one phone message was long; the PO answered the three usage ones and delegated the rest ("¿podemos decidir e iterar rápido?"). Next time, put the usage questions first and keep the technical ones until usage is clear.
- **Change:** ask about usage before anything else, in a short message of its own.

---

## 2026-11-18 — Brief + v0.1 spec to baseline in one day (streamlined Light profile)

- **Tried:** one-page Brief plus one spec per version instead of the separate Light documents; one spec-reviewer pass on both; questions to the PO as one numbered list with a default each.
- **Worked:** kickoff to baseline in a day. The PO answered nine questions with "Ok a todo" from the phone. The spec-reviewer pass still paid off: it found 5 blockers that would have reached the code (missing anchor rules, wrong example offsets, unhandled shares).
- **Didn't:** hand-computed example offsets were off by one; a research report's claim about MRSF (0-based lines) was wrong and only the primary source caught it.
- **Change:** compute worked examples by script from a fixture file kept in the repo, and check any format rule a spec relies on against the primary text before review, not after.
