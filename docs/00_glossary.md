# Glossary — Glosa

> Living document. Opens with the Project Brief and is updated at every phase.

Standard entry format:

```
**[Term]** — [Full definition in one or two sentences].
Related to: [term1], [term2].
Introduced in: [name of the document where it first appears].
Updated: [date if the definition evolved from a previous version].
```

---

**Comment** — A note the PO attaches to a passage of a Markdown document in Glosa. Stored in app storage, never in the document itself.
Related to: Anchor, Export.
Introduced in: 01_project_brief.md.

**Anchor** — The data that ties a comment to its passage: the exact quoted text, some context before and after it, and its position in the source file.
Related to: Comment, Document fingerprint.
Introduced in: 01_project_brief.md.

**Document fingerprint** — A hash of the document's bytes. It identifies one version of a document, so comments belong to the version they were written on, and Claude can check that the export matches the file in the repository.
Related to: Anchor, Export.
Introduced in: 01_project_brief.md.

**Export** — The text Glosa produces from a document's comments for Claude to read: file name, document fingerprint, source line numbers, exact quote and comment for each one. Leaves the app by copy or share.
Related to: Comment, Review loop.
Introduced in: 01_project_brief.md.

**Review loop** — One round of review: Claude sends a document to the phone, the PO comments on it in Glosa, exports the comments into the Remote Control chat, and Claude applies them in the repository.
Related to: Export, Remote Control.
Introduced in: 01_project_brief.md.

**Remote Control** — Claude Code feature that lets the PO use a Claude Code session running on the PC from the Claude mobile app.
Related to: Review loop.
Introduced in: 01_project_brief.md.

**Block** — A unit of the rendered document that holds text: a paragraph, heading, list item, block-quote paragraph, table cell or code block. In v0.1 a selection for a comment stays within one block.
Related to: Anchor, Comment.
Introduced in: v0.1_spec.md.

**MRSF** — Markdown Review Sidecar Format v1.0 (draft): an open format for review comments on a Markdown file, kept outside the file and anchored to source lines and columns. Glosa stores its comments in MRSF's JSON form.
Related to: Comment, Anchor.
Introduced in: v0.1_spec.md (decisions.md 2026-11-18 — Comment storage format).

**Source text** — The Markdown file's content as written, with its markup (`**`, `[ ](…)`, `> `…). Anchors, line numbers and quotes refer to it.
Related to: Rendered text, Position map.
Introduced in: v0.1_spec.md.

**Rendered text** — The text the PO sees on screen after the Markdown is rendered, without markup.
Related to: Source text, Position map.
Introduced in: v0.1_spec.md.

**Position map** — The renderer's table from each rendered character back to its position in the source text. It turns a selection on screen into an anchor.
Related to: Anchor, Source text, Rendered text.
Introduced in: v0.1_spec.md.

**Document copy** — The private copy of a document's text that the app keeps with its comments, because a file opened through "Open with" grants no lasting access.
Related to: Document fingerprint.
Introduced in: 01_project_brief.md.

**Document version** — One exact content of a document, identified by its document fingerprint. A changed file is a new version with no comments in v0.1.
Related to: Document fingerprint, Re-anchoring.
Introduced in: 01_project_brief.md.

**Re-anchoring** — Finding a comment's passage again after the document changed. Planned for a later version, following MRSF.
Related to: Anchor, Orphan comment.
Introduced in: 01_project_brief.md.

**Orphan comment** — A comment whose passage cannot be found after re-anchoring. MRSF requires keeping it, never discarding it silently.
Related to: Re-anchoring.
Introduced in: 01_project_brief.md.

**PO (Product Owner)** — The project's only user and decision maker.
Related to: Producer.
Introduced in: 01_project_brief.md.

**Producer** — Claude's role in this project: runs the process, drafts documents, delegates to subagents and brings decisions to the PO.
Related to: PO.
Introduced in: v0.1_spec.md.

**SAF (Storage Access Framework)** — Android's system for opening files chosen by the user, without broad storage permissions. The only file access the app uses.
Related to: Document copy.
Introduced in: 01_project_brief.md.

**Spike** — A short, throwaway prototype that answers a technical question before feature code is written. In v0.1, it chooses the selection approach.
Related to: Position map.
Introduced in: 01_project_brief.md.

**Annotated copy** — A new `.md` file Glosa exports with the document's text and each comment inserted next to its passage in CriticMarkup. Line numbers match the original. Never replaces the original file.
Related to: Export, CriticMarkup, Document copy.
Introduced in: v0.1 spec (§3.5), 2026-11-18.

**CriticMarkup** — A plain-text convention for review marks in Markdown; Glosa uses `{==highlighted text==}` followed by `{>>comment<<}`.
Related to: Annotated copy.
Introduced in: v0.1 spec (§3.5), 2026-11-18.
