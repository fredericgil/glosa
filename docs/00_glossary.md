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

**AI agent** — An AI assistant that works in a project repository: it writes the Markdown documents the reviewer reads in Glosa, and reads the exported comments to find and apply them.\
Related to: Export, Review loop, Remote session.\
Introduced in: 01_project_brief.md (2026-11-19).

**Reviewer** — The person who uses Glosa: someone who reviews documents an AI agent writes, such as a PO or a functional analyst. Until v0.2.0 the PO is the only one.\
Related to: PO, Comment, AI agent.\
Introduced in: 01_project_brief.md (2026-11-19).

**Comment** — A note the reviewer attaches to a passage of a Markdown document in Glosa. Stored in app storage, never in the document itself.\
Related to: Anchor, Export.\
Introduced in: 01_project_brief.md.\
Updated: 2026-11-19 ("the PO" became "the reviewer").

**Anchor** — The data that ties a comment to its passage: the exact quoted text, some context before and after it, and its position in the source file.\
Related to: Comment, Document fingerprint.\
Introduced in: 01_project_brief.md.

**Document fingerprint** — A hash of the document's bytes. It identifies one version of a document, so comments belong to the version they were written on, and the AI agent can check that the export matches the file in the repository.\
Related to: Anchor, Export, Review log. Not the same as Certificate fingerprint.\
Introduced in: 01_project_brief.md.\
Updated: 2026-11-19 (wording).

**Export** — The text Glosa produces from a document's comments for the AI agent to read: file name, document fingerprint, source line numbers, exact quote and comment for each one. Leaves the app by copy or share.\
Related to: Comment, Review loop, AI agent.\
Introduced in: 01_project_brief.md.\
Updated: 2026-11-19 (wording).

**Review loop** — One round of review: the AI agent sends a document to the phone, the reviewer comments on it in Glosa, exports the comments into the agent's remote session, and the agent applies them in the repository.\
Related to: Export, Remote session, AI agent.\
Introduced in: 01_project_brief.md.\
Updated: 2026-11-19 (wording; "PO" became "reviewer").

**Remote session** — A session of the AI agent that runs on the PC and that the reviewer uses from the agent's chat app on the phone.\
Related to: Review loop, AI agent.\
Introduced in: 01_project_brief.md.\
Updated: 2026-11-19 (term renamed).

**Block** — A unit of the rendered document that holds text: a paragraph, heading, list item, block-quote paragraph, table cell or code block. In v0.1 a selection for a comment stays within one block.\
Related to: Anchor, Comment.\
Introduced in: v0.1_spec.md.

**MRSF** — Markdown Review Sidecar Format v1.0 (draft): an open format for review comments on a Markdown file, kept outside the file and anchored to source lines and columns. Glosa stores its comments in MRSF's JSON form.\
Related to: Comment, Anchor.\
Introduced in: v0.1_spec.md (decisions.md 2026-11-18 — Comment storage format).

**Source text** — The Markdown file's content as written, with its markup (`**`, `[ ](…)`, `> `…). Anchors, line numbers and quotes refer to it.\
Related to: Rendered text, Position map.\
Introduced in: v0.1_spec.md.

**Rendered text** — The text the reviewer sees on screen after the Markdown is rendered, without markup.\
Related to: Source text, Position map.\
Introduced in: v0.1_spec.md.\
Updated: 2026-11-19 (the PO became the reviewer).

**Position map** — The renderer's table from each rendered character back to its position in the source text. It turns a selection on screen into an anchor.\
Related to: Anchor, Source text, Rendered text.\
Introduced in: v0.1_spec.md.

**Document copy** — The private copy of a document's text that the app keeps with its comments, because a file opened through "Open with" grants no lasting access.\
Related to: Document fingerprint.\
Introduced in: 01_project_brief.md.

**Document version** — One exact content of a document, identified by its document fingerprint. A changed file is a new version with no comments in v0.1.\
Related to: Document fingerprint, Re-anchoring.\
Introduced in: 01_project_brief.md.

**Re-anchoring** — Finding a comment's passage again after the document changed. Planned for a later version, following MRSF.\
Related to: Anchor, Orphan comment.\
Introduced in: 01_project_brief.md.

**Orphan comment** — A comment whose passage cannot be found after re-anchoring. MRSF requires keeping it, never discarding it silently.\
Related to: Re-anchoring.\
Introduced in: 01_project_brief.md.

**PO (Product Owner)** — The project's decision maker. Reviews and approves the documents, and is the app's first reviewer.\
Related to: Producer, Reviewer.\
Introduced in: 01_project_brief.md.\
Updated: 2026-11-19 (was "the project's only user and decision maker"; users are now reviewers in general).

**Producer** — The AI agent's role in this project's process: runs the process, drafts documents, delegates to subagents and brings decisions to the PO.\
Related to: PO, AI agent.\
Introduced in: v0.1_spec.md.\
Updated: 2026-11-19 (wording).

**SAF (Storage Access Framework)** — Android's system for opening files chosen by the user, without broad storage permissions. The only file access the app uses.\
Related to: Document copy.\
Introduced in: 01_project_brief.md.

**Spike** — A short, throwaway prototype that answers a technical question before feature code is written. In v0.1, it chooses the selection approach.\
Related to: Position map.\
Introduced in: 01_project_brief.md.

**Annotated copy** — A new `.md` file Glosa exports with the document's text and each comment inserted next to its passage in CriticMarkup. Line numbers match the original. Never replaces the original file.\
Related to: Export, CriticMarkup, Document copy.\
Introduced in: v0.1 spec (§3.5), 2026-11-18.

**CriticMarkup** — A plain-text convention for review marks in Markdown; Glosa uses `{==highlighted text==}` followed by `{>>comment<<}`.\
Related to: Annotated copy.\
Introduced in: v0.1 spec (§3.5), 2026-11-18.

**Front matter** — A block of metadata in YAML between `---` lines at the start of a Markdown file. Glosa shows it as a code block labelled "Front matter".\
Related to: Block.\
Introduced in: v0.1_spec.md (FR-28); label in v0.2_spec.md.

**In-app text size** — The document text size chosen in Glosa's Settings (85 % to 150 %). It multiplies the phone's system font scale, which applies to every app; it changes the document and the comments, not the app's menus and bars.\
Related to: Rendered text.\
Introduced in: v0.2_spec.md (2026-11-19).

**Release key** — The private key that signs every public Glosa APK, on every channel. Android installs an update only if it is signed with the same key as the installed app. The PO creates and keeps it.\
Related to: Certificate fingerprint, Reproducible build.\
Introduced in: 01_project_brief.md (2026-11-19).

**Certificate fingerprint** — The SHA-256 hash of the release key's certificate, published in the README and the F-Droid metadata so that anyone can check who signed an APK. Not the same as Document fingerprint.\
Related to: Release key.\
Introduced in: v0.2_spec.md (2026-11-19).

**Reproducible build** — A build that anyone can repeat from the source code and get the same APK, apart from the signature. F-Droid uses it to publish the developer-signed APK: it rebuilds the app, copies the developer's signature onto its own build and checks that the result verifies.\
Related to: Release key, Inclusion request.\
Introduced in: 01_project_brief.md (2026-11-19).

**Inclusion request** — The request to add an app to F-Droid's main repository (the default catalogue of the F-Droid client): a merge request with the app's build metadata, reviewed by F-Droid's volunteers.\
Related to: Reproducible build, fastlane metadata.\
Introduced in: 01_project_brief.md (2026-11-19).

**fastlane metadata** — The folder of store texts and images (`fastlane/metadata/android/<language>/`) that F-Droid reads to build the app's page.\
Related to: Inclusion request.\
Introduced in: v0.2_spec.md (2026-11-19).

**Security audit** — The check of the repository, its history, the app and the build for security problems that must pass before anything is published (release checklist RC-04; v0.2.0 spec NFR-16 until 2026-11-20). Every finding is fixed or accepted by the PO with a reason.\
Related to: Privacy pass.\
Introduced in: 01_project_brief.md (2026-11-19).

**Privacy pass** — The check that no public file names another project of the PO, holds personal data beyond the author's name and GitHub no-reply address, or holds a secret (release checklist RC-05; v0.2.0 spec NFR-17 until 2026-11-20).\
Related to: Security audit, Public document.\
Introduced in: v0.2_spec.md (2026-11-19).

**Release checklist** — `docs/release_checklist.md`: the work the project does before a release (signing procedure, reproducible build, audit, privacy pass, store texts, README, GitHub release, the PO's review of public documents), as checks with a pass criterion. A version spec holds only what the app does or has; everything the project does to publish goes here.\
Related to: Security audit, Privacy pass, Public document.\
Introduced in: release_checklist.md (2026-11-20).

**Public document** — Any file that becomes public with the repository or the store pages (Markdown files, store texts, screenshots, the store icon), except source code and standard licence texts. The PO reviews each one in the version that is published (release checklist RC-09; v0.2.0 spec NFR-24 until 2026-11-20).\
Related to: Review log.\
Introduced in: v0.2_spec.md (2026-11-19).

**Review log** — `docs/verification/document_reviews.md`: one row per PO review of a public document, with the document fingerprint of the version reviewed.\
Related to: Public document, Document fingerprint.\
Introduced in: v0.2_spec.md (2026-11-19).

**Visitor** — A person who reads the public GitHub repository, for example to decide whether to install Glosa or to judge the work behind it. Not necessarily a reviewer.\
Related to: Reviewer.\
Introduced in: v0.2_spec.md (2026-11-19).
