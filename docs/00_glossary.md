# Glossary — Glosa

> Living document. Opens with the Project Brief and is updated at every phase.\
> **Reviewed by:** the PO, up to v0.2.0; the v0.3 changes by the producer (decisions.md 2026-11-29 — v0.2.0 postmortem: process changes for v0.3, C8).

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

**Document fingerprint** — A hash (SHA-256) of the document's bytes. It identifies one version of a document, so comments belong to the version they were written on, and the AI agent can check that the export matches the file in the repository.\
Related to: Anchor, Export, Review log. Not the same as Certificate fingerprint.\
Introduced in: 01_project_brief.md.\
Updated: 2026-11-19 (wording); 2026-11-21 (names the hash).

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

**Block** — A unit of the rendered document that holds text: a paragraph, heading, list item, block-quote paragraph, table cell or code block. Until v0.3 a selection for a comment stayed within one block; from v0.3 it can run across blocks. The reading position counts a whole table as one item (spec.md §3.1).\
Related to: Anchor, Comment, Text (display limits), Reading position.\
Introduced in: v0.1_spec.md.\
Updated: 2026-12-01 (selection across blocks, spec.md FR-82); 2026-12-03 (the reading position's item).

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

**Document version** — One exact content of a document, identified by its document fingerprint. A changed file is a new version with no comments (several rounds, with comments carried over, are planned for v0.4).\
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

**CriticMarkup** — A plain-text convention for review marks in Markdown; Glosa uses `{==highlighted text==}` followed by `{>>comment<<}`. In the annotated copy, CriticMarkup that was already in the document is escaped with a backslash, so it cannot pass for a comment.\
Related to: Annotated copy.\
Introduced in: v0.1 spec (§3.5), 2026-11-18.\
Updated: 2026-12-01 (marks from the document escaped, spec.md FR-94).

**Front matter** — A block of metadata in YAML between `---` lines at the start of a Markdown file. Glosa shows it as a code block labelled "Front matter".\
Related to: Block.\
Introduced in: v0.1_spec.md (FR-28).\
Updated: 2026-11-19 (the label, v0.2_spec.md FR-62).

**In-app text size** — The document text size chosen in Glosa's Settings (85 % to 150 %). It multiplies the phone's system font scale, which applies to every app; it changes the document and the comments, not the app's menus and bars.\
Related to: Rendered text.\
Introduced in: v0.2_spec.md (2026-11-19).

**Release key** — The private key that signs every public Glosa APK, on every channel. Android installs an update only if it is signed with the same key as the installed app. The PO creates and keeps it.\
Related to: Certificate fingerprint, Reproducible build.\
Introduced in: 01_project_brief.md (2026-11-19).

**Certificate fingerprint** — The SHA-256 hash of the release key's certificate, published in the README and in the F-Droid build metadata (`AllowedAPKSigningKeys`, release checklist RC-10) so that anyone can check who signed an APK. Not the same as Document fingerprint.\
Related to: Release key.\
Introduced in: v0.2_spec.md (2026-11-19).

**Reproducible build** — A build that anyone can repeat from the source code and get the same APK, apart from the signature. F-Droid uses it to publish the developer-signed APK: it rebuilds the app, copies the developer's signature onto its own build and checks that the result verifies.\
Related to: Release key, Inclusion request.\
Introduced in: 01_project_brief.md (2026-11-19).

**Inclusion request** — The request to add an app to F-Droid's main repository (the default catalogue of the F-Droid client): a merge request with the app's build metadata, reviewed by F-Droid's volunteers (release checklist RC-10).\
Related to: Reproducible build, fastlane metadata.\
Introduced in: 01_project_brief.md (2026-11-19).\
Updated: 2026-11-21 (now a release checklist item; was spec US-16).

**fastlane metadata** — The folder of store texts and images (`fastlane/metadata/android/<language>/`) that F-Droid reads to build the app's page.\
Related to: Inclusion request.\
Introduced in: v0.2_spec.md (2026-11-19).

**Security audit** — The check of the repository, its history, the app and the build for security problems that must pass before anything is published (release checklist RC-04; v0.2.0 spec NFR-16 until 2026-11-20). Every finding is fixed or accepted by the PO with a reason.\
Related to: Privacy pass, Hostile document.\
Introduced in: 01_project_brief.md (2026-11-19).\
Updated: 2026-11-20 (moved from the spec to the release checklist).

**Privacy pass** — The check that no public file names another project of the PO, holds a secret, or holds personal data beyond the author's name, the GitHub user name and the GitHub no-reply address (release checklist RC-05; v0.2.0 spec NFR-17 until 2026-11-20).\
Related to: Security audit, Public document.\
Introduced in: v0.2_spec.md (2026-11-19).\
Updated: 2026-11-20 (moved to the release checklist); 2026-11-21 (the GitHub user name allowed).

**Release checklist** — `docs/release_checklist.md`: the work the project does before a release (signing procedure, reproducible build, F-Droid scanner, audit, privacy pass, store texts, README, GitHub release, the PO's review of public documents, the F-Droid inclusion request), as checks with a pass criterion. The spec holds only what the app does or has; everything the project does to publish goes here.\
Related to: Security audit, Privacy pass, Public document.\
Introduced in: release_checklist.md (2026-11-20).\
Updated: 2026-11-21 (F-Droid scanner and inclusion request named).

**Public document** — Any file that becomes public with the repository or the store pages (Markdown files, store texts, screenshots, the store icon), except source code and standard licence texts. The PO reviews each one in the version that is published (release checklist RC-09; v0.2.0 spec NFR-24 until 2026-11-20).\
Related to: Review log.\
Introduced in: v0.2_spec.md (2026-11-19).\
Updated: 2026-11-20 (moved to the release checklist).

**Review log** — A private file, `docs/verification/document_reviews.md`, not published: one row per PO review of a public document, with the document fingerprint of the version reviewed. The verification report gives its totals.\
Related to: Public document, Document fingerprint.\
Introduced in: v0.2_spec.md (2026-11-19).\
Updated: 2026-11-22, kept private (decisions.md 2026-11-22 — Working files kept private).

**Visitor** — A person who reads the public GitHub repository, for example to decide whether to install Glosa or to judge the work behind it. Not necessarily a reviewer.\
Related to: Reviewer.\
Introduced in: v0.2_spec.md (2026-11-19).

**Passage** — The text a comment is attached to: a selection in the rendered document, in one block or across several, anchored to its place in the source text.\
Related to: Comment, Commented passage, Anchor, Block.\
Introduced in: 01_project_brief.md.\
Updated: 2026-12-01 (selection across blocks, spec.md FR-82).

**Commented passage** — A passage with at least one comment. Glosa shows it highlighted, and a tap on it shows its comments. Earlier documents also call it "highlighted passage".\
Related to: Passage, Comment, Comment list.\
Introduced in: v0.1_spec.md.\
Updated: 2026-11-21 (one name for "highlighted passage" and "commented passage").

**Comment list** — The bottom sheet that lists comments, in one of three modes: all of the document's comments, titled "Comments (N)", with a ⋮ menu when there is at least one; the comments of one passage, opened by tapping it, titled "Comments on this passage (N)"; or, from a block's TalkBack action "Show comments", the comments of every passage in that block, titled after it ("Comments on this paragraph (N)").\
Related to: Comment, Commented passage, Block action.\
Introduced in: v0.1_spec.md.\
Updated: 2026-11-20 (the two modes and their titles, v0.2_spec.md FR-52, FR-53); 2026-12-01 (the block mode, spec.md FR-52, FR-92).

**Openable link** — A link Glosa may open after dialog D4: its target is a single, well-formed `http`, `https` or `mailto` address, as spec.md §2.9 (Definitions) states exactly. Any other link opens nothing.\
Related to: Valid host, Hidden character, User part.\
Introduced in: v0.2_spec.md (2026-11-21).

**Valid host** — The host of an openable link, in its ASCII form: a domain name of letters, digits, `-` and `_` whose last label starts with a letter, an IPv4 address of four decimal numbers, or an IPv6 address in brackets (spec.md §2.9).\
Related to: Openable link, ASCII form of a host.\
Introduced in: v0.2_spec.md (2026-11-21).

**ASCII form of a host** — A host name with letters outside ASCII written in ASCII (`xn--…`, IDNA 2003). Glosa shows and opens this form, so that a look-alike letter from another alphabet cannot pass for a familiar one.\
Related to: Valid host, Openable link.\
Introduced in: v0.2_spec.md (2026-11-19).

**Hidden character** — A character that shows nothing or changes how the text around it is shown, such as a zero-width space or a right-to-left override: Unicode categories Cc, Cf, Zl, Zp, Zs other than the space, and the property Default_Ignorable_Code_Point. In a link's address, Glosa shows each one as `<U+XXXX>` and warns (W2).\
Related to: Openable link.\
Introduced in: v0.2_spec.md (2026-11-21).

**User part** — The text before the last `@` in a web address's authority, such as `google.com` in `https://google.com@other.example/`. It is not the website; Glosa warns which host the link really goes to (W1).\
Related to: Openable link, Valid host.\
Introduced in: v0.2_spec.md (2026-11-20).

**Hostile document** — A Markdown document built to crash or freeze the app, for example with very deep nesting, huge tables, very long lines or many links. From v0.2.0 strangers can send one; spec NFR-25 lists the made-up ones Glosa must handle.\
Related to: Security audit, Display limit.\
Introduced in: 01_project_brief.md (2026-11-19, R12).

**Display limit** — One of five sizes beyond which Glosa does not show a document, because drawing it would freeze the phone: more than 100,000 texts, a table with more than 1,000 cells (extra cells beyond the header's count included), a run of more than 10,000 characters without a space, a text with more than 1,000 inline styles, or a text with more than 100,000 characters; from v0.3 a code block's label counts for the run and the length. Glosa shows a message that names the limit and the line where it is broken instead.\
Related to: Hostile document, Code block label.\
Introduced in: v0.2_spec.md (2026-11-21, FR-66).\
Updated: 2026-12-03 (spec.md §2.10: extra cells, FR-110; the code block's label, FR-109).\
Updated: 2026-11-21 (run limit lowered from 50,000, text length limit added, after the security review).

**Channel** — A way to get Glosa: GitHub releases or F-Droid (Google Play later). Every channel ships APKs signed with the same release key, so the reviewer can switch between them.\
Related to: Release key, Release APK.\
Introduced in: 01_project_brief.md (2026-11-19).

**Release APK** — The signed APK of a public version: the one published on GitHub, which F-Droid's rebuild must match. The release checklist's checks run on the published one, identified by its SHA-256.\
Related to: Release key, Reproducible build, Channel.\
Introduced in: v0.2_spec.md (2026-11-19).

**Gap** — A requirement found to be wrong, impossible or different from what the code does, during implementation or review. It is classified (implement differently, defer, cancel), the spec is updated first, and it is logged in `decisions.md` under a title that starts "Gap detected:".\
Related to: Verification report.\
Introduced in: CLAUDE.md (the project's method).

**Verification report** — `docs/verification/v<version>_verification.md`: every requirement of a version with its method, evidence and result, plus the results of the release checklist.\
Related to: Gap, Release checklist.\
Introduced in: v0.1_spec.md.

**TalkBack** — Android's screen reader, which reads aloud the labels of what is on screen. Every control in Glosa has a TalkBack label (spec.md NFR-09).\
Related to: Reviewer.\
Introduced in: v0.1_spec.md.

**Themed icon** — The single-colour layer of an app's launcher icon, which Android 13 and later tint to match the wallpaper (spec.md NFR-23).\
Related to: Release APK.\
Introduced in: v0.2_spec.md (2026-11-19).

**Web address** — A link target that starts with `http:` or `https:`, then `//`, an optional user part, a valid host and an optional port, as spec.md §2.9 (Definitions) states exactly. One of the two kinds of openable link.\
Related to: Openable link, Valid host, User part.\
Introduced in: v0.2_spec.md (2026-11-21).

**Email address** — A link target that starts with `mailto:` and holds exactly one address: a local part of standard characters, `@` and a valid host, as spec.md §2.9 (Definitions) states exactly. The other kind of openable link.\
Related to: Openable link, Valid host.\
Introduced in: v0.2_spec.md (2026-11-21).

**Text (display limits)** — One selectable text of the rendered document: a paragraph, heading, code block or table cell. The display limits count texts, and message M11 calls them blocks of text; the same unit as Block.\
Related to: Block, Display limit.\
Introduced in: v0.2_spec.md (2026-11-21).

**Sidecar** — A file kept next to a document that holds data about it, such as review comments, without changing the document. MRSF is a sidecar format; Glosa keeps its MRSF data inside the app instead.\
Related to: MRSF.\
Introduced in: v0.1_spec.md.

**Sideloading** — Installing an APK from a file, outside an app store. The PO installed every version this way; a download from a GitHub release is installed the same way.\
Related to: Release APK, Channel.\
Introduced in: 01_project_brief.md (A4).

**Fixture** — A test file kept in the repository with fixed content, so that a test or a worked example gives the same result every time: `docs/fixtures/anchor_fixture.md` for the anchoring examples, `docs/fixtures/perf_40k.md` for NFR-08.\
Related to: Anchor.\
Introduced in: v0.1_spec.md.

**Spec** — `docs/spec.md`: the complete description of what the app does or has, for the agents that build it and for reviewers, updated in place with a list of changes per version. From v0.3 it replaces one spec file per version (`docs/v0.1_spec.md`, `docs/v0.2_spec.md`).\
Related to: Release checklist, Gap.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Selection bar** — The bar at the bottom of the document screen while text is selected: it shows the selection's source lines and a Comment button, and says when the selection is too long to comment.\
Related to: Passage, Comment.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Reading position** — Where the reviewer left a document version: the item at the top of the document (a block, or a whole table) and how far it was scrolled, kept so that the version reopens there.\
Related to: Document version, Block.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Reading surface** — The document screen's text as a whole: how Glosa draws the blocks and lets the reviewer select across them. From v0.3, one selection container over the whole document; before, one read-only text field per block.\
Related to: Block, Selection menu, Selection bar.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Selection handle** — One of the two markers Android draws at the ends of a selection; dragging one moves that end.\
Related to: Selection menu, Selection bar.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Selection menu** — The small menu Android shows over a selection, with Copy and the items apps add; Glosa adds Comment.\
Related to: Selection bar, Selection handle.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Loading screen** — What Glosa shows while a document opens: a progress indicator, "Opening…" and Cancel; after 10 seconds without the file, a text saying it has not arrived yet.\
Related to: Document copy.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Block action** — A TalkBack action that each block with text offers: "Comment on this paragraph" (heading, cell, code block), with the whole block as the passage, and "Show comments".\
Related to: TalkBack, Block, Comment list.\
Introduced in: spec.md (v0.3, 2026-12-01).

**CriticMarkup mark** — One of the ten sequences that open or close a CriticMarkup mark: `{++`, `{--`, `{~~`, `{==`, `{>>` and `++}`, `--}`, `~~}`, `==}`, `<<}`. In the annotated copy, those found in the document are escaped with a backslash.\
Related to: CriticMarkup, Annotated copy.\
Introduced in: spec.md (v0.3, 2026-12-01).

**Recents index** — The private file that lists the documents on Home: name, fingerprint, last opened time, number of comments and, from v0.3, the reading position.\
Related to: Document copy, Reading position.\
Introduced in: v0.1_spec.md (§3.1); named here 2026-12-01.

**Link reference definition** — A Markdown line that gives a link's address apart from the text, such as `[n]: https://example.com "Title"`, so that `[text][n]` links to it. From v0.3 Glosa shows definitions as written, in a code block, so that a selection across blocks cannot quote one the reviewer has not seen.\
Related to: Openable link, Block.\
Introduced in: spec.md (v0.3, 2026-12-02, FR-108).

**Code block label** — The info string written after the opening fence of a code block, such as `kotlin` in ```` ```kotlin ````, shown as written in small text at the top of the block. It is not part of the commentable text.\
Related to: Block, Display limit.\
Introduced in: spec.md (v0.3, 2026-12-02, FR-109).

**Edge scrolling** — While the reviewer drags a selection handle near the top or the bottom of the document area, the document scrolls and the selection grows with it.\
Related to: Selection handle, Selection bar.\
Introduced in: spec.md (v0.3, 2026-12-01, FR-89).

**Jump emphasis** — The stronger highlight a commented passage gets for 1.5 seconds after the reviewer taps its comment in the comment list and the document scrolls to it.\
Related to: Comment list, Commented passage.\
Introduced in: spec.md (v0.3, 2026-12-01, FR-107).

**Product copy** — A short private document per version, written for the PO to read on the phone: its stories, screens, texts and scope. The PO's approval of it is the design freeze; it is deleted once the version is published, and the decisions it held are recorded in decisions.md.\
Related to: Spec, Freeze points.\
Introduced in: decisions.md 2026-11-29 (C8).

**Freeze points** — The three points after which a version takes no new work: the design freeze (the PO approves the product copy), the spec freeze (the spec's one baseline per version, after the independent reviewers) and the code freeze (every inspection and device test has run; only blocking defects are fixed after it). In decisions.md, entries titled "v0.3 code freeze: …" record the work that leads to the code freeze, its reviews and device tests; the point itself is reached when all of it has run.\
Related to: Product copy, Spec, Release candidate.\
Introduced in: decisions.md 2026-11-29 (C9).\
Updated: 2026-12-03 (what the "code freeze" entries of decisions.md record).

**Release candidate** — An APK built like the final one but signed with a test key, installed beside the published app so the PO can use it for a few days while the checks on the APK run; the release key signs only the final APK.\
Related to: Release APK, Release key, Freeze points.\
Introduced in: decisions.md 2026-11-29 (C9).
