# Decision log — Glosa

Captures all relevant project decisions: analysis, design decisions with functional consequences, and gaps detected during implementation.

**Reviewed by:** the PO, every entry up to 2026-11-29. From 2026-11-30 the PO closes each decision in the conversation and the producer reviews its entry against it; the PO approves word for word the entries that quote the PO or touch something sensitive to publish (decisions.md 2026-11-30 — Decision entries: closed by the PO, reviewed by the producer).

Entry format:

```
### [DATE] — [BRIEF TITLE]

- **Status:** active
- **Decision:** what was decided
- **Context:** why this needed to be decided
- **Alternatives discarded:** what was considered and why it wasn't chosen
- **Consequences:** what this implies going forward
```

## Index

Read first: the entries marked ★. **Type:** what the decision is about. **Origin:** where it started.
- **PO** — the PO asked for it or raised the problem.
- **Proposal** — the producer's proposal, usually with a recommended default, accepted by the PO.
- **Changed** — the producer's proposal, which the PO changed or chose against.
- **Found** — a gap or a fact found by a test, a review agent, research or the producer's checks; the fix was accepted by the PO.

Superseded entries keep their place, with their status saying what replaced them. Entries whose title starts "Gap detected:" record a requirement found wrong during the work.

| Date | Decision | Type | Origin |
|---|---|---|---|
| 2026-11-18 | [Project profile: Light](#2026-11-18--project-profile-light) | Process | Proposal |
| 2026-11-18 | [Project language: English (docs and code), Spanish (conversation)](#2026-11-18--project-language-english-docs-and-code-spanish-conversation) | Process | Proposal |
| 2026-11-18 | [Working model: PO + producer + subagents (carried over from a previous project)](#2026-11-18--working-model-po--producer--subagents-carried-over-from-a-previous-project) | Process | PO |
| 2026-11-18 | [Purpose and users: a phone review tool for documents written by Claude](#2026-11-18--purpose-and-users-a-phone-review-tool-for-documents-written-by-claude) | Product | PO |
| 2026-11-18 | [Non-negotiable constraints](#2026-11-18--non-negotiable-constraints) | Product | PO |
| 2026-11-18 | [Licences: GPL-3.0-or-later for code, CC BY 4.0 for documentation](#2026-11-18--licences-gpl-30-or-later-for-code-cc-by-40-for-documentation) | Release | Proposal |
| 2026-11-18 | [Comment storage: inside the app, out through export; sidecar next to the `.md` deferred](#2026-11-18--comment-storage-inside-the-app-out-through-export-sidecar-next-to-the-md-deferred) | Design | Proposal |
| 2026-11-18 | ★ [Build the app instead of using an existing review route](#2026-11-18--build-the-app-instead-of-using-an-existing-review-route) | Product | PO |
| 2026-11-18 | [Revision of Project profile: Light, streamlined](#2026-11-18--revision-of-project-profile-light-streamlined) | Process | PO |
| 2026-11-18 | ★ [v0.1 includes exact text selection](#2026-11-18--v01-includes-exact-text-selection) | Product | Changed |
| 2026-11-18 | [v0.1 scope, target date and success criteria](#2026-11-18--v01-scope-target-date-and-success-criteria) | Product | Proposal |
| 2026-11-18 | ★ [Comment storage format: MRSF v1.0 (JSON form)](#2026-11-18--comment-storage-format-mrsf-v10-json-form) | Design | Proposal |
| 2026-11-18 | [Selection approach decided in a spike](#2026-11-18--selection-approach-decided-in-a-spike) | Design | Proposal |
| 2026-11-18 | [PO confirmations on the Brief and v0.1 spec](#2026-11-18--po-confirmations-on-the-brief-and-v01-spec) | Product | Proposal |
| 2026-11-18 | [App name: Glosa](#2026-11-18--app-name-glosa) | Product | Proposal |
| 2026-11-18 | [Selection approach: one read-only text field per block (spike result)](#2026-11-18--selection-approach-one-read-only-text-field-per-block-spike-result) | Design | Found |
| 2026-11-18 | [Gap detected: a selection cannot span blocks](#2026-11-18--gap-detected-a-selection-cannot-span-blocks) | Design | Found |
| 2026-11-18 | [Export an annotated copy as a file (in v0.1)](#2026-11-18--export-an-annotated-copy-as-a-file-in-v01) | Product | PO |
| 2026-11-19 | [Public release: goal, channels and money](#2026-11-19--public-release-goal-channels-and-money) | Release | PO |
| 2026-11-19 | [Release version v0.2.0: publication plus minimal app improvements](#2026-11-19--release-version-v020-publication-plus-minimal-app-improvements) | Release | Changed |
| 2026-11-19 | [v0.2.0 app improvements: all ten review proposals](#2026-11-19--v020-app-improvements-all-ten-review-proposals) | Product | Proposal |
| 2026-11-19 | [The PO reviews the documents before baseline](#2026-11-19--the-po-reviews-the-documents-before-baseline) | Process | Proposal |
| 2026-11-19 | [PO review of the Brief: four documentation conventions](#2026-11-19--po-review-of-the-brief-four-documentation-conventions) | Process | PO |
| 2026-11-19 | [Brief A1 measured from the SC2 tally](#2026-11-19--brief-a1-measured-from-the-sc2-tally) | Process | Proposal |
| 2026-11-19 | [Release signing: one key for every channel, reproducible builds for F-Droid](#2026-11-19--release-signing-one-key-for-every-channel-reproducible-builds-for-f-droid) | Release | Proposal |
| 2026-11-19 | [v0.2.0 release details: name, donations, screenshots, README, date, success criteria](#2026-11-19--v020-release-details-name-donations-screenshots-readme-date-success-criteria) | Release | Proposal |
| 2026-11-19 | ★ [Security audit before publication](#2026-11-19--security-audit-before-publication) | Security | PO |
| 2026-11-19 | [The PO reviews every v0.2.0 document](#2026-11-19--the-po-reviews-every-v020-document) | Process | PO |
| 2026-11-19 | [Revision of The PO reviews every v0.2.0 document](#2026-11-19--revision-of-the-po-reviews-every-v020-document) | Process | PO |
| 2026-11-19 | ★ [Revision of Release signing: no F-Droid signature](#2026-11-19--revision-of-release-signing-no-f-droid-signature) | Release | Found |
| 2026-11-19 | [PO review of public documents: phone copies, review log, volume](#2026-11-19--po-review-of-public-documents-phone-copies-review-log-volume) | Process | PO |
| 2026-11-19 | [PO decisions on the v0.2.0 spec review](#2026-11-19--po-decisions-on-the-v020-spec-review) | Product | Proposal |
| 2026-11-19 | [Baseline of the Brief and the v0.2.0 spec](#2026-11-19--baseline-of-the-brief-and-the-v020-spec) | Process | Proposal |
| 2026-11-19 | [Gap detected: message ID M5 is already used by the code](#2026-11-19--gap-detected-message-id-m5-is-already-used-by-the-code) | Design | Found |
| 2026-11-19 | [Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9)](#2026-11-19--publication-readiness-readme-measured-problem-atomic-requirements-verified-sources-history-pd9) | Release | Proposal |
| 2026-11-19 | [Publication readiness: PO answers on notes, FR-11, commit trailers, history rewrite, template](#2026-11-19--publication-readiness-po-answers-on-notes-fr-11-commit-trailers-history-rewrite-template) | Process | Proposal |
| 2026-11-19 | ★ [Source check of the Brief: the build decision holds; Brief corrected](#2026-11-19--source-check-of-the-brief-the-build-decision-holds-brief-corrected) | Product | Found |
| 2026-11-20 | ★ [The spec holds only what the app does or has](#2026-11-20--the-spec-holds-only-what-the-app-does-or-has) | Process | Proposal |
| 2026-11-20 | [v0.2.0 spec revision: US-17 rewritten by the PO](#2026-11-20--v020-spec-revision-us-17-rewritten-by-the-po) | Product | Changed |
| 2026-11-20 | [v0.2.0 spec revision: links inside a commented passage](#2026-11-20--v020-spec-revision-links-inside-a-commented-passage) | Product | PO |
| 2026-11-20 | [v0.2.0 spec revision: FR-11, first answers](#2026-11-20--v020-spec-revision-fr-11-first-answers) | Product | Proposal |
| 2026-11-20 | [v0.2.0 spec revision: FR-40, comment list from a passage](#2026-11-20--v020-spec-revision-fr-40-comment-list-from-a-passage) | Product | Proposal |
| 2026-11-20 | [v0.2.0 spec revision: FR-37, third-party licences](#2026-11-20--v020-spec-revision-fr-37-third-party-licences) | Product | Proposal |
| 2026-11-20 | [Full reading before the new baseline: how it runs](#2026-11-20--full-reading-before-the-new-baseline-how-it-runs) | Process | PO |
| 2026-11-20 | [Gap detected: lines meant to show apart are joined when rendered](#2026-11-20--gap-detected-lines-meant-to-show-apart-are-joined-when-rendered) | Process | PO |
| 2026-11-20 | [Full reading of the v0.2.0 spec: PO comments](#2026-11-20--full-reading-of-the-v020-spec-po-comments) | Product | PO |
| 2026-11-20 | [Reporting a problem without a GitHub account](#2026-11-20--reporting-a-problem-without-a-github-account) | Product | PO |
| 2026-11-20 | [Revision closed: v0.2.0 spec baseline](#2026-11-20--revision-closed-v020-spec-baseline) | Process | PO |
| 2026-11-21 | [spec-reviewer report of 2026-11-20: PO decisions, round 1 of 3](#2026-11-21--spec-reviewer-report-of-2026-11-20-po-decisions-round-1-of-3) | Product | Proposal |
| 2026-11-21 | [spec-reviewer report of 2026-11-20: PO decisions, round 2 of 3](#2026-11-21--spec-reviewer-report-of-2026-11-20-po-decisions-round-2-of-3) | Product | Proposal |
| 2026-11-21 | [Gap detected: a link's host is checked more loosely than FR-41 says](#2026-11-21--gap-detected-a-links-host-is-checked-more-loosely-than-fr-41-says) | Security | Found |
| 2026-11-21 | [spec-reviewer report of 2026-11-20: PO decisions, round 3 of 3](#2026-11-21--spec-reviewer-report-of-2026-11-20-po-decisions-round-3-of-3) | Release | Proposal |
| 2026-11-21 | [Gap detected: a received file's name can place the annotated copy outside its folder](#2026-11-21--gap-detected-a-received-files-name-can-place-the-annotated-copy-outside-its-folder) | Security | Found |
| 2026-11-21 | [Gap detected: Glosa opens a `file:` address that another app sends to it directly](#2026-11-21--gap-detected-glosa-opens-a-file-address-that-another-app-sends-to-it-directly) | Security | Found |
| 2026-11-21 | ★ [Gap detected: hostile documents freeze or close the app (NFR-25)](#2026-11-21--gap-detected-hostile-documents-freeze-or-close-the-app-nfr-25) | Security | Found |
| 2026-11-21 | [v0.2.0 spec baseline after the spec-reviewer report](#2026-11-21--v020-spec-baseline-after-the-spec-reviewer-report) | Process | Proposal |
| 2026-11-21 | [Publisher name: the PO's own name](#2026-11-21--publisher-name-the-pos-own-name) | Release | PO |
| 2026-11-21 | [Gap detected: FR-49's instrumented test cannot match an older phone's Unicode data exactly](#2026-11-21--gap-detected-fr-49s-instrumented-test-cannot-match-an-older-phones-unicode-data-exactly) | Design | Found |
| 2026-11-21 | [Docker access: the PO grants it and removes it](#2026-11-21--docker-access-the-po-grants-it-and-removes-it) | Security | Changed |
| 2026-11-21 | [F-Droid metadata: categories and the release APK's name](#2026-11-21--f-droid-metadata-categories-and-the-release-apks-name) | Release | Changed |
| 2026-11-21 | [GitHub repository: a private copy after the first secrets scan](#2026-11-21--github-repository-a-private-copy-after-the-first-secrets-scan) | Release | Proposal |
| 2026-11-21 | [Gap detected: older file versions in the history name other projects and the PO's phone](#2026-11-21--gap-detected-older-file-versions-in-the-history-name-other-projects-and-the-pos-phone) | Release | Found |
| 2026-11-21 | [Gap detected: the independent security review finds ways to mislead the reviewer or stop the app](#2026-11-21--gap-detected-the-independent-security-review-finds-ways-to-mislead-the-reviewer-or-stop-the-app) | Security | Found |
| 2026-11-22 | [Build-tool libraries with known vulnerabilities accepted for v0.2.0 (RC-04 (2))](#2026-11-22--build-tool-libraries-with-known-vulnerabilities-accepted-for-v020-rc-04-2) | Security | Proposal |
| 2026-11-22 | [Security policy: advisories, credit, no bug bounty](#2026-11-22--security-policy-advisories-credit-no-bug-bounty) | Security | Proposal |
| 2026-11-22 | ★ [Gap detected: a quoted passage can carry hidden text into the export](#2026-11-22--gap-detected-a-quoted-passage-can-carry-hidden-text-into-the-export) | Security | PO |
| 2026-11-22 | [MobSF findings on the release APK accepted for v0.2.0 (RC-04 (4))](#2026-11-22--mobsf-findings-on-the-release-apk-accepted-for-v020-rc-04-4) | Security | Proposal |
| 2026-11-22 | [Working files kept private](#2026-11-22--working-files-kept-private) | Process | PO |
| 2026-11-22 | [Privacy word list: the name of the session-link line leaves the history](#2026-11-22--privacy-word-list-the-name-of-the-session-link-line-leaves-the-history) | Release | Proposal |
| 2026-11-22 | [Public records state the PO's decisions as facts](#2026-11-22--public-records-state-the-pos-decisions-as-facts) | Process | PO |
| 2026-11-23 | [Final review of the public documents before publication](#2026-11-23--final-review-of-the-public-documents-before-publication) | Process | Proposal |
| 2026-11-28 | [Gap detected: selection handles are misplaced after scrolling and cut off at the screen's edges](#2026-11-28--gap-detected-selection-handles-are-misplaced-after-scrolling-and-cut-off-at-the-screens-edges) | Product | PO |
| 2026-11-28 | [Two defects found in the release verification are fixed before publication](#2026-11-28--two-defects-found-in-the-release-verification-are-fixed-before-publication) | Product | Found |
| 2026-11-28 | [NFR-09: what each view gives to TalkBack is inspected on the emulator](#2026-11-28--nfr-09-what-each-view-gives-to-talkback-is-inspected-on-the-emulator) | Process | PO |
| 2026-11-28 | [Gap detected: two TalkBack labels differ from the spec](#2026-11-28--gap-detected-two-talkback-labels-differ-from-the-spec) | Product | Found |
| 2026-11-29 | [The private repository on GitHub is created again before the rewritten history is pushed](#2026-11-29--the-private-repository-on-github-is-created-again-before-the-rewritten-history-is-pushed) | Release | Proposal |
| 2026-11-29 | [Gap detected: GitHub does not notify the PO of an issue the PO opens](#2026-11-29--gap-detected-github-does-not-notify-the-po-of-an-issue-the-po-opens) | Release | Found |
| 2026-11-29 | [Gap detected: F-Droid asks for 3 months of active development before inclusion](#2026-11-29--gap-detected-f-droid-asks-for-3-months-of-active-development-before-inclusion) | Release | Found |
| 2026-11-29 | [v0.2.0 postmortem: process changes for v0.3](#2026-11-29--v020-postmortem-process-changes-for-v03) | Process | Proposal |
| 2026-11-30 | [Decision entries: closed by the PO, reviewed by the producer](#2026-11-30--decision-entries-closed-by-the-po-reviewed-by-the-producer) | Process | Proposal |
| 2026-11-30 | [Repository security for v0.3: dependency submission, immutable releases, OpenSSF Scorecard](#2026-11-30--repository-security-for-v03-dependency-submission-immutable-releases-openssf-scorecard) | Security | Found |
| 2026-11-30 | ★ [v0.3 scope: comment better; several rounds move to v0.4](#2026-11-30--v03-scope-comment-better-several-rounds-move-to-v04) | Product | Changed |
| 2026-12-01 | [v0.3 design freeze: the PO's answers on the product design](#2026-12-01--v03-design-freeze-the-pos-answers-on-the-product-design) | Product | Proposal |
| 2026-12-01 | [v0.3 spec freeze: the PO's answers on the reviews; Select all removed](#2026-12-01--v03-spec-freeze-the-pos-answers-on-the-reviews-select-all-removed) | Product | Found |
| 2026-12-02 | [Usage limits: one agent at a time, a context budget, session cut points](#2026-12-02--usage-limits-one-agent-at-a-time-a-context-budget-session-cut-points) | Process | Proposal |
| 2026-12-02 | [v0.3 target date: 2026-12-11](#2026-12-02--v03-target-date-2026-12-11) | Release | Proposal |
| 2026-12-02 | [v0.3 code freeze: three visible changes from the build](#2026-12-02--v03-code-freeze-three-visible-changes-from-the-build) | Product | Found |
| 2026-12-02 | [v0.3 release candidate: "Glosa RC" beside the published app](#2026-12-02--v03-release-candidate-glosa-rc-beside-the-published-app) | Release | Proposal |
| 2026-12-02 | [v0.3 code freeze: the security review's findings](#2026-12-02--v03-code-freeze-the-security-reviews-findings) | Security | Found |
| 2026-12-02 | [v0.3 code freeze: the architect's review](#2026-12-02--v03-code-freeze-the-architects-review) | Security | Found |
| 2026-12-02 | [v0.3 code freeze: the accessibility review; what fails a Must now, the rest in v0.4](#2026-12-02--v03-code-freeze-the-accessibility-review-what-fails-a-must-now-the-rest-in-v04) | Product | Found |
| 2026-12-03 | [TalkBack checked on the emulator, with TalkBack built from its source](#2026-12-03--talkback-checked-on-the-emulator-with-talkback-built-from-its-source) | Process | PO |
| 2026-12-03 | [v0.3 code freeze: edge scrolling moves with the finger, not on its own](#2026-12-03--v03-code-freeze-edge-scrolling-moves-with-the-finger-not-on-its-own) | Product | Found |
| 2026-12-04 | [Signed releases: a minisign signature next to each APK](#2026-12-04--signed-releases-a-minisign-signature-next-to-each-apk) | Release | Proposal |
| 2026-12-04 | [CodeQL from a workflow instead of GitHub's default setup](#2026-12-04--codeql-from-a-workflow-instead-of-githubs-default-setup) | Security | Proposal |
| 2026-12-04 | [Contributions: issues only, no pull requests for now](#2026-12-04--contributions-issues-only-no-pull-requests-for-now) | Process | Proposal |
| 2026-12-04 | [Best Practices badge: in progress, not passing](#2026-12-04--best-practices-badge-in-progress-not-passing) | Security | Changed |
| 2026-12-05 | [v0.3.0's container checks run on the code-freeze commit](#2026-12-05--v030s-container-checks-run-on-the-code-freeze-commit) | Release | Proposal |
| 2026-12-05 | [MobSF findings accepted again for v0.3.0 (RC-04 (4))](#2026-12-05--mobsf-findings-accepted-again-for-v030-rc-04-4) | Security | Proposal |

## Entries

### 2026-11-18 — Project profile: Light

- **Status:** ~~active~~ superseded — see 2026-11-18 — Revision of Project profile: Light, streamlined
- **Decision:** md_editor follows the Light profile of the SDD template (`CLAUDE.md`): 03+04+05 merged into `03_requirements.md`; 06/07/08 only if applicable, each omission declared here before it happens.
- **Context:** one user (the PO), no complex business rules, and the PO wants to iterate fast. The PO accepted the producer's recommended defaults for the kickoff questions not answered explicitly, to iterate fast (2026-11-18).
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
- **Decision:** the user is Product Owner; Claude is producer (process, coordination, drafting, delegation to subagents). The working norms learned in phases 01–03 of a previous project apply from the start (`CLAUDE.md`, "Working norms carried over from a previous project"). The PO talks to the session mainly from the Claude mobile app through Remote Control.
- **Context:** the PO asked to use the same method as in a previous project and to work from the phone (2026-11-17).
- **Alternatives discarded:** starting from the bare template — would repeat lessons already learned.
- **Consequences:** `STATUS.md` holds the producer's state; `docs/methodology_notes.md` records what changes in this project.

---

### 2026-11-18 — Purpose and users: a phone review tool for documents written by Claude

- **Status:** active
- **Decision:** the app's first purpose is to let the PO read Markdown documents written by Claude (specs, plans, notes from Claude Code projects) on the phone and comment on them, so that Claude can read the comments and act on them. For now the only user is the PO. The PO wants a usable product fast and improves it in short iterations. The tool must work for any Claude Code project, not only this one.
- **Context:** PO's answers to kickoff questions 7–9 (2026-11-18): for now the app is only for the PO, who wants to iterate and have a product fast; it is for commenting on documents for Claude, and the PO wants to use it in other Claude Code projects. The documents reach the phone as downloads.
- **Alternatives discarded:** a general-purpose Markdown annotator for any reader from day one — the PO's initial request read that way, but the real need is narrower and sets the priorities.
- **Consequences:** the way comments get back to Claude (export format and route from the phone to a Claude session) becomes a core requirement, not an extra. Features that only matter for long-term annotation of changing files (re-anchoring, resolve state, colours) can move to later iterations if the PO agrees. A public F-Droid release stays the long-term target (non-negotiables entry).

---

### 2026-11-18 — Non-negotiable constraints

- **Status:** active
- **Decision:** as stated in the PO's request (`docs/inputs/2026-11-17_po_request.md`): free software under GPL-3.0-or-later, designed for F-Droid; no telemetry, analytics, ads or accounts; no `INTERNET` permission in the manifest; local-first; FOSS, F-Droid-compatible dependencies only (no Google Play Services, Firebase, etc.); Kotlin + Jetpack Compose, minSdk 26; reproducible builds (pinned versions, no hidden binaries); file access only through the Storage Access Framework (`ACTION_OPEN_DOCUMENT` / `ACTION_OPEN_DOCUMENT_TREE`, persistable URI permissions), never `MANAGE_EXTERNAL_STORAGE`. The `.md` file is never written.
- **Context:** set by the PO as non-negotiable in the initial request. The reasons, confirmed by the PO on 2026-11-22: privacy, since documents and comments never leave the phone; free software, so anyone can check what the app does; and F-Droid, which checks both before publishing.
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
- **Context:** the PO delegated the choice to the producer (2026-11-18). The documents will be downloads on the phone; opening a single file (or receiving it through "Open with"/share) gives the app access to that file only, not to its folder, so the app cannot create a file beside it without asking for folder access. The comments' reader is Claude, not another app looking next to the `.md`.
- **Alternatives discarded:** sidecar beside the `.md` with folder access (`ACTION_OPEN_DOCUMENT_TREE`) — extra permission step for every download folder, and the file would still have to travel back to Claude; asking where to save a sidecar on the first comment of each file — one more dialog per document for no gain in the review loop.
- **Consequences:** changes item 4 of the PO's initial MVP list. The JSON format stays versioned so a sidecar mode can be added later without a new format. Comments survive closing the app.

---

### 2026-11-18 — Build the app instead of using an existing review route

- **Status:** active
- **Decision:** the PO's review need is met by building md_editor, not by an existing route.
- **Context:** before starting, the producer compared the ways the PO could already review Claude's documents from the phone. After the comparison the PO chose to build the app (2026-11-18). The reason, confirmed by the PO on 2026-11-22: no existing route both worked on the phone alone and gave Claude comments it could match to their passage without asking; the closest ones need the cloud, a PC or the network, against the non-negotiables.
- **Alternatives discarded:** Claude Docs comments on claude.ai — closest to the need and available today, but cloud-hosted, not free software, needs the network, and the repo `.md` must be copied in both directions; GitHub pull request review in the GitHub app — line comments on raw Markdown, uncomfortable on a phone, needs a GitHub remote, public if the repo is public; editing a copy with a free Markdown editor (e.g. Markor) and writing `> PO:` notes — raw text without rendering, the whole file has to travel back; the chat, one piece per message as in a previous project — only works for documents that split well, clumsy for pointing at a sentence.
- **Consequences:** the existing routes stay available while the app is built. The app's value has to show against them: rendered reading, comments on the passage itself, and an export Claude can match without asking.
- **Confirmed:** 2026-11-18, after the alternatives research (`docs/research/alternatives_2026-11-18.md`) found Plannotator: free software that sends comments straight to Claude Code, reachable from the phone only over Tailscale, needs the PC and the network, no login. The PO kept the decision.

---

### 2026-11-18 — Revision of Project profile: Light, streamlined

- **Status:** active; partly superseded: a short Brief instead of a one-page one — see 2026-11-19 — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9); partly superseded: one complete spec updated in place instead of one spec file per version, from v0.3 — see 2026-11-29 — v0.2.0 postmortem: process changes for v0.3 (C2)
- **Decision:** the Light profile is reduced further. Documents: a one-page Brief for the whole product; then, for each version, one spec file (`docs/vX.Y_spec.md`) holding the user stories with Given/When/Then criteria, a requirements table (ID, EARS text, MoSCoW, verification), a data/format section when the version stores data, and flows or views only when they branch. The INVEST check is a short inline note on the stories that have an issue, not a full table. One `spec-reviewer` pass per spec before code. The glossary keeps only terms an outsider could misread. `decisions.md`, `BACKLOG.md` and the gap procedure stay as they are. Retro per version in `docs/methodology_notes.md`, 3–5 lines. Documentation commits at baseline; code commits small.
- **Context:** on 2026-11-18 the PO asked to streamline the documentation as far as possible and to have v0.1 as soon as possible. The tool is meant to speed up the PO's other projects.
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

- **Status:** active; partly superseded: export to a file moved into v0.1 — see 2026-11-18 — Export an annotated copy as a file (in v0.1)
- **Decision:** v0.1 covers the review loop:
  - open a `.md` from the file picker and from "Open with"/share;
  - render it (CommonMark + GFM);
  - select text and comment;
  - list comments to edit, delete and jump to the passage;
  - keep comments per document version;
  - export for Claude by copy or share;
  - light/dark following the system; UI in Spanish and English.

  The rest of the initial request moves to later versions: resolve, colours, re-anchoring and orphans, in-app text size, export to a file. Target date for v0.1: **2026-11-25**. The success criteria are SC1–SC5 in `docs/01_project_brief.md`.
- **Context:** the producer proposed the split, the date and the criteria (Brief PD1, PD2); the PO agreed (2026-11-18). Each review round works on a fresh version of the document, so re-anchoring and resolve are not needed for the first loop.
- **Alternatives discarded:** the full initial MVP list in v0.1 — re-anchoring and its orphan handling are the second hardest part after text selection, and they add nothing to the first review loop.
- **Consequences:** the Brief's scope and success criteria are no longer proposals; `docs/v0.1_spec.md` follows this scope.

---

### 2026-11-18 — Comment storage format: MRSF v1.0 (JSON form)

- **Status:** active
- **Decision:** md_editor stores each document's comments in the JSON form of the Markdown Review Sidecar Format (MRSF) v1.0. Comment fields used: `id`, `author`, `timestamp`, `text`, `resolved`, `selected_text`, `selected_text_hash`, `line`, `end_line`, `start_column`, `end_column`. App-specific data goes in `x_` fields, which MRSF reserves for tools and requires them to preserve. Those fields are: document fingerprint, line-ending normalisation, context before and after the quote, edit time and app version. Rules checked against the MRSF text in `docs/research/mrsf_check_2026-11-18.md`. This replaces the W3C-based format first drafted in `docs/v0.1_spec.md`; the `version` field the PO asked for is MRSF's `mrsf_version`.
- **Context:** the alternatives research found MRSF, an open draft format for review comments next to Markdown files. Tools for it already exist: a Claude Code skill, an MCP server, a CLI and a VS Code extension. It anchors to source positions and defines re-anchoring and orphans, which matches md_editor's design. The producer proposed aligning with it; the PO agreed (2026-11-18).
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
- **Context:** spec-reviewer (2026-11-18) left eight questions that change behaviour or scope. The producer sent them with a default each; the PO accepted all of them in one reply (2026-11-18). The same message carried the producer's plan: close the baseline, commit, create the Gradle project and start the selection spike. The producer read the reply as approval of that plan too, including baseline of both documents.
- **Alternatives discarded:** listed per question in the message to the PO: a ready-made renderer first; backup on; expanding the quote to whole inline elements; an in-app counter for SC2; scope holding over the date.
- **Consequences:** the "pending" boxes are removed; the Brief and `docs/v0.1_spec.md` reach baseline 2026-11-18.
- **Lesson (2026-11-22):** a baseline should not ride on a reply to other questions. Later baselines were each asked for explicitly.

---

### 2026-11-18 — App name: Glosa

- **Status:** active
- **Decision:** the app is called **Glosa**. applicationId `io.github.fredericgil.glosa`, hosted on GitHub. The repository folder and the tmux/Remote Control session keep the working name `md_editor`.
- **Context:** Brief PD4. "Glosa" is a note written in the margin to explain a text, in Spanish, and "gloss" is the same idea in English. The producer proposed it with Postil, Acota and Margen as alternatives; a web search found no app with those names (not exhaustive). The PO accepted (2026-11-18).
- **Alternatives discarded:** Postil, Acota, Margen — less clear to an English reader or closer to existing words in other products; keeping `md_editor` — the app does not edit.
- **Consequences:** the applicationId cannot change once the app is on F-Droid. App strings, fastlane metadata, MRSF `x_app` and the export header use "Glosa". Renaming the folder is optional and would need the `md_editor` shell function and Remote Control session renamed too.

---

### 2026-11-18 — Selection approach: one read-only text field per block (spike result)

- **Status:** ~~active~~ superseded from v0.3 — see 2026-11-30 — v0.3 scope: comment better; several rounds move to v0.4 (one selection container over the whole document)
- **Decision:** text selection uses candidate 2 of `docs/v0.1_spec.md` §6: one read-only Compose `BasicTextField` per paragraph, heading, code block and table cell. The field exposes the exact selected range. Inline styles come in through a visual transformation with identity offsets, so the selected range is the rendered range, and the position map of `:core:markdown` turns it into the source range. "Comment" is added to the system selection menu (`appendTextContextMenuComponents`). Candidates 1 and 3 were not built.
- **Context:** decisions.md 2026-11-18 — Selection approach decided in a spike. Results on 2026-11-18, on an Android 16 emulator (API 36, 1080×2400), with the release build:
  - E1–E7 reproduced exactly by touch selection: line, end line, columns and `selected_text` all match §3.2, table cell (E6) and code block (E7) included;
  - selection handles, magnifier and menu (Copy, Select all, Comment) work; the keyboard never opens;
  - NFR-08: the 40 KB fixture (`docs/fixtures/perf_40k.md`) is shown in 61–94 ms (3 runs; limit 2 s);
  - the same E1–E7 run as JVM tests from the rendered side (`:core:markdown`) and the source side (`:core:anchoring`).
  
  Confirmed on the PO's phone the same day, with the spike APK:
  - touch selection and the anchor panel work on the sample;
  - NFR-08: the 40 KB fixture is shown in 77 ms on the PO's phone;
  - Glosa appears in "Open with" for a `.md` received in the Claude app, which settles US-01's MIME doubt (T🟡).
- **Alternatives discarded:** `SelectionContainer` + `SelectionState` — gives the selected text, not its offsets, so it would need a search that fails on repeated words; `TextView` in `AndroidView` — exact too, but tables, theming and font scale would have to be rebuilt outside Compose. Not needed once candidate 2 met every exit criterion.
- **Consequences:** a selection cannot extend past one block, because each block is its own field. FR-25's condition therefore never happens, and FR-16 (Could) cannot be built on this approach; both go to the PO as a gap. Commonmark gives source positions in table cells, so risk R3 is retired.

---

### 2026-11-18 — Gap detected: a selection cannot span blocks

- **Status:** ~~active~~ superseded from v0.3 — see 2026-11-30 — v0.3 scope: comment better; several rounds move to v0.4 (a selection runs across blocks, `docs/spec.md` FR-82)
- **Decision:** classification (b) defer. FR-16 (commenting across blocks, Could) moves to Won't for v0.1. FR-25 now says the selection stays within one block, and message M1 is removed, since it can no longer appear. Spec updated: US-05, FR-16, FR-25, MoSCoW line, Won't table, messages.
- **Context:** with one read-only text field per block (decisions.md 2026-11-18 — Selection approach), a selection handle stops at the block's edge. The producer proposed the change with "accept" as default; the PO's answer described what the app did instead of saying yes or no, and the producer read it as acceptance and said so in the reply (2026-11-18).
- **Alternatives discarded:** keeping FR-16 as Could — it needs a different selection approach (one field per document or the app's own selection), which the spike showed is not needed for the review loop.
- **Consequences:** a passage that runs over two paragraphs takes two comments. Reconsider in a later version if that proves limiting.

---

### 2026-11-18 — Export an annotated copy as a file (in v0.1)

- **Status:** active
- **Decision:** v0.1 adds two Should export actions: **Share file** (Android share sheet, through a `FileProvider`) and **Save file** (system "create document" dialog). Both produce an annotated copy, `<name>.review.md`: the document text with each comment in CriticMarkup next to its passage, line numbers unchanged (`docs/v0.1_spec.md` §3.5, FR-29, FR-30). Copy and Share of the text export stay as they are. NFR-03 is reworded so that the only output stream to shared storage is a new file the PO creates.
- **Context:** after the first real round the PO asked to export the file with the comments. The producer researched it (`docs/research/export_file_2026-11-18.md`): a `.md` attached in the Remote Control chat from the PO's phone reaches the session intact (tested 2026-11-18), and no new permission is needed. The producer proposed annotated copy + share + save, in v0.1; the PO agreed (2026-11-18).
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
- **Context:** the PO asked to discuss publishing and monetising after v0.1.0; the producer sent channels, monetisation options, prerequisites and four questions with defaults. PO answers 2026-11-19: visibility above all; yes to a public repository, to explore including the project in the PO's portfolio; GitHub and the official F-Droid, ending up on the Play Store; and money only if it does not hurt visibility or the portfolio. The producer read the third answer as a proposal it agrees with, and the fourth as donations yes, paid Play listing no, by the PO's own condition; both readings stated in the reply.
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

---

### 2026-11-19 — Release version v0.2.0: publication plus minimal app improvements

- **Status:** active
- **Decision:** the release version is v0.2.0 and holds the publication work plus the minimal app improvements a public first version needs. Which improvements is decided after a UI/UX review of v0.1.0 that the producer runs and brings to the PO as proposals; the PO named a settings menu as an example.
- **Context:** first of five questions to scope the release spec (decisions.md 2026-11-19 — Public release). Options sent: (a) publication plus a minimal "About" screen (producer's default), (b) publication only, (c) publication plus one or two improvements. PO answer 2026-11-19: option (c), with a review of what minimal things the app lacks (a UI and UX review, a settings menu, and so on). Read as option (c), with the improvements chosen from a review instead of the existing candidate list.
- **Alternatives discarded:** (a) and (b): faster, but the PO wants the app reviewed for missing basics before strangers see it.
- **Consequences:** the release spec waits for the UI/UX review and the PO's choice of improvements; the other four scoping questions (history and privacy, release key, reproducible builds, minor details) can go in parallel. The review report goes to `docs/research/`.

---

### 2026-11-19 — v0.2.0 app improvements: all ten review proposals

- **Status:** active
- **Decision:** v0.2.0 includes the ten proposals of the UI/UX review (`docs/research/ux_review_2026-11-19.md`, F1–F10): (1) a full colour scheme in Glosa's palette; (2) standard icons in the top bar; (3) a ⋮ menu with Settings and About; (4) Settings with theme (system, light, dark) and document text size; (5) About with version, licence, source link and third-party licences, and later the donation link; (6) a three-step hint on the empty Home; (7) "Remove" and "Delete all" moved into menus, and a title on the comment list; (8) tappable links (FR-11); (9) small polish: front matter, a scroll cue on wide tables, a proper monochrome launcher icon; (10) a TalkBack pass (NFR-09). Mark as resolved, highlight colours, re-anchoring and the backlog items stay out (v0.3 candidates).
- **Context:** the producer sent F1–F10 with "Sí" as the default for each, an estimate (most under half a day, Settings about a day) and the question whether anything else is missing in daily use. The PO agreed (2026-11-19). Read as all ten in and nothing else missing.
- **Alternatives discarded:** a smaller set (only colours, About and the menu): faster, but the PO asked for the missing basics to be covered before strangers see the app.
- **Consequences:** the v0.2.0 spec gets user stories and requirements for Settings, About, the first-run hint and tappable links; FR-11 moves from Could to Must; the in-app text size and theme choice move from Brief §7 "Later versions" into v0.2.0, so the Brief scope is updated when the spec is written. Settings are stored on the device only (no backup, no network), like everything else.

---

### 2026-11-19 — The PO reviews the documents before baseline

- **Status:** active
- **Decision:** the PO reads and comments on the documents themselves, in Glosa on the phone, before they reach baseline. Order: (1) a PO review round on the Brief (baseline 2026-11-18), whose comments the producer applies together with the v0.2.0 scope changes; (2) the v0.2.0 spec, read in full before baseline; (3) optionally a light pass on `docs/v0.1_spec.md`, whose findings feed v0.2.0. The 2026-11-18 baseline stays in the log as it happened.
- **Context:** the Brief and the v0.1 spec reached baseline on 2026-11-18 through the PO's one-reply acceptance of the open questions, read by the producer as approval of the baseline too (decisions.md 2026-11-18 — PO confirmations on the Brief and v0.1 spec). The spec-reviewer agent had read them; the PO had not. The producer proposed the review order above; the PO agreed and would review later, at a time of their choosing (2026-11-19).
- **Alternatives discarded:** keeping a baseline by an answer to questions for v0.2.0 too: faster, but an answer to questions is not a reading of the document. Rewriting the record of the 2026-11-18 baseline: discarded, the log records what happened.
- **Consequences:** the Brief is frozen until the PO reports back (working norm "Freeze"). A "PO review" round is a new step before every baseline from v0.2.0 on; it is a candidate learning for `docs/methodology_notes.md` at the v0.2.0 retro. Question 2 of the release scoping (history and privacy) waits until after these review rounds.

---

### 2026-11-19 — PO review of the Brief: four documentation conventions

- **Status:** active
- **Decision:**
  - **Other projects:** no repository file names the PO's other projects or gives details of them. They appear only as "a previous project" or "another project", as cases and experience. This applies to every current file: past entries of this log (meaning unchanged; names inside quotes go in brackets), `CLAUDE.md`, notes, verification records and test fixtures. Names left in the commit history are settled with the history question of the release scoping.
  - **The PO's role:** the README gets a "My role" section that states exactly what the PO did (brought the method, wrote the initial request, decided scope with reasons, reviewed and approved the documents) and what the AI agent did under the PO's direction (drafting, code). The Brief's user role becomes "Reviewer": a person who reviews documents an AI agent writes, such as a PO or a functional analyst.
  - **IDs:** goals, assumptions, risks, success criteria and pending decisions keep their IDs, which other documents cite and which let a person or an AI cite without ambiguity. Each gets a short title in front ("**Single user (A2)** — …"), and they are listed in order.
  - **Provider:** product documents (Brief, specs, glossary, app texts, F-Droid metadata) speak of "the AI agent" and do not name the provider. The provider is named only in documents about the project: the README section on how it was built, `CLAUDE.md`, `docs/methodology_notes.md` and this log. Past entries of this log keep their wording, except for the names of other projects.
  - **Editorial, applied by the producer:** the Brief's scope section is rewritten in three blocks (v0.1 done, v0.2.0 in progress, later, each item with one sentence on what it is for); the time horizon gets the PO's reason for iterating fast.
- **Context:** the PO reviewed the Brief in Glosa on the phone (6 comments, 2026-11-19; all located without a clarifying question, `docs/verification/sc2_tally.md`). Comments: no other projects named, and no details of them; it would help to note that the PO acts as functional analyst as well as PO; the scope paragraph was too compact; whether the numbering was needed, since the documentation should work well for humans and for machines or AI; whether to speak of Claude, or of AI without naming the provider; and the reason for the time horizon: the tool helps AI projects progress, including its own improvement, so iterating fast to an MVP made sense. The producer proposed the four conventions with a default each, and stated how it read the provider comment; the PO agreed to all (2026-11-19). Read as all four defaults accepted, the provider reading included.
- **Alternatives discarded:** names only out of the Brief (the comment asked for no names at all); the role stated in the Brief's impact line (that line is about review volume); dropping the IDs (other documents cite them); naming the provider in the Brief (the PO wants it only in project documents).
- **Consequences:** the Brief goes back to `review` and reaches baseline with the v0.2.0 spec, once the release questions it depends on are resolved (its new pending decisions PD6–PD9). Success criteria SC1 and SC2 are reworded provider-neutral with the same meaning. `docs/v0.1_spec.md` and the glossary get the same wording change, with no requirement changed. The README's "My role" section is written with the portfolio README in v0.2.0.

---

### 2026-11-19 — Brief A1 measured from the SC2 tally

- **Status:** active; partly superseded: the tally is a private file, and its rows go into the verification report without document names — see 2026-11-22 — Working files kept private
- **Decision:** assumption A1 (at least 5 documents reviewed per week) is measured from `docs/verification/sc2_tally.md`, which already records every review round with its date and document. On 2026-12-23, when SC2 closes, the producer reports A1 as confirmed or not. The count is a lower bound: it only holds reviews done in Glosa and reported.
- **Context:** in the second Brief review round the PO asked whether A1 was being measured. It was not. The producer proposed the tally, at no extra effort, with leaving A1 unmeasured as the alternative; the PO agreed (2026-11-19).
- **Alternatives discarded:** leaving A1 unmeasured: it only supports the problem statement and the product exists, but a free measure is better than none.
- **Consequences:** the Brief's A1 and the tally's header say so; the 2026-12-23 SC2 report includes A1.

---

### 2026-11-19 — Release signing: one key for every channel, reproducible builds for F-Droid

- **Status:** ~~active~~ superseded in its fallback only — see 2026-11-19 — Revision of Release signing: no F-Droid signature. Who signs is revised too: see 2026-11-19 — PO decisions on the v0.2.0 spec review, point 2.
- **Decision:**
  - One release key signs every channel: GitHub releases, the F-Droid build and, later, Google Play (Play App Signing with the developer's uploaded key).
  - The PO creates the key in their own terminal, with a command the producer supplies; passwords never pass through the chat. The keystore stays outside the repository, with copies in two places (for example a password manager and an offline copy).
  - F-Droid publishes the developer-signed APK, which takes a reproducible build: F-Droid rebuilds from source and ships the signed APK only if the two match (F-Droid metadata `Binaries` and `AllowedAPKSigningKeys`, `docs/research/technical_2026-11-18.md` Q5).
  - Fallback: if the build does not reproduce after one day of work, F-Droid signs the app with its own key; the producer logs it as a gap and brings it to the PO.
- **Context:** questions 3 and 4 of the release scoping, merged because one depends on the other. Options sent: (a) one key for every channel, with reproducible builds (producer's default); (b) one key per channel, F-Droid and Google signing with their own. The PO chose (a) (2026-11-19).
- **Alternatives discarded:** (b): simpler at first, but a user who changes channel has to uninstall and loses their comments. Keeping the PC's debug key: it is not meant for distribution.
- **Consequences:**
  - Installing v0.2.0 on the PO's phone needs an uninstall: comments, copies and recents are lost (backup is off, Brief R6). The PO exports pending comments first.
  - Losing the key blocks updates with the same signature on every channel, so the copies matter.
  - The build reads the signing data from a file outside version control (`keystore.properties` and keystores are already in `.gitignore`); the v0.2.0 spec states the key parameters, checked against Google's and F-Droid's requirements.
  - Brief PD6 and PD7 are resolved.

---

### 2026-11-19 — v0.2.0 release details: name, donations, screenshots, README, date, success criteria

- **Status:** active
- **Decision:**
  1. **Repository name on GitHub:** `glosa`, like the app and its applicationId. The local folder keeps `md_editor`.
  2. **Donations:** not in v0.2.0; added in a later version once a tax adviser confirms (decisions.md 2026-11-19 — Public release).
  3. **Screenshots** for F-Droid and GitHub: taken by the producer on the emulator with a made-up document; 4 per language (home with the three-step hint, document with comments, comment editor, export) plus one in dark mode.
  4. **README** in English: "My role" (what the PO did and what the AI agent did), "How it was built" (the only place that names the provider), the document table and the results against the success criteria.
  5. **Date:** v0.2.0 published on **2026-11-30**. If the plan slips, the date moves before the improvements are cut: it is the first public impression and there is no external deadline (the opposite of the v0.1 rule).
  6. **Success criteria:** SC6 — by 2026-11-30, v0.2.0 is published as a signed release in the public GitHub repository and the F-Droid inclusion request is submitted. SC7 — before that request is submitted, F-Droid's scanner reports no warnings and F-Droid's rebuild matches the signed APK exactly.
- **Context:** question 5 of the release scoping, sent as a numbered list with a default each. The PO accepted all six (2026-11-19).
- **Alternatives discarded:** keeping `md_editor` as the repository name (the app does not edit); donations from day one (tax question open); the v0.1 rule "the date holds and scope gives way" (no external deadline, and v0.2.0 is what strangers see first).
- **Consequences:** Brief PD8 is resolved; SC6 and SC7 are added to the Brief; the v0.2.0 spec plans backwards from 2026-11-30.

---

### 2026-11-19 — Security audit before publication

- **Status:** active; partly superseded: the gate moved from the spec to release checklist RC-04 — see 2026-11-20 — The spec holds only what the app does or has
- **Decision:** before the repository becomes public and before the first release, the project goes through an exhaustive security audit. It is a release gate in the v0.2.0 spec: nothing is published until its findings are fixed or accepted by the PO with a reason. Its scope is proposed by the producer and settled in the v0.2.0 spec, which the PO reads in full.
- **Context:** on 2026-11-19, with the answers to question 5, the PO asked for an exhaustive security audit before publishing.
- **Alternatives discarded:** none raised; publishing without an audit is ruled out by the PO.
- **Consequences:** the audit adds work before 2026-11-30; by the date rule above, the date moves rather than the audit being cut. A professional external audit is outside the budget (none), so the audit uses free tools, the producer and an independent reviewer agent.

---

### 2026-11-19 — The PO reviews every v0.2.0 document

- **Status:** ~~active~~ superseded — see 2026-11-19 — Revision of The PO reviews every v0.2.0 document
- **Decision:** the PO reviews every document v0.2.0 produces or changes before it is final or published, not only the spec: the v0.2.0 spec, the Brief, the glossary, the README, the store texts (fastlane), the CHANGELOG, the security audit report and the verification report. The producer sends each one when it is ready, one at a time. From v0.1, the spec (optional light pass, decisions.md 2026-11-19 — The PO reviews the documents before baseline) and the v0.1 verification report are offered too.
- **Context:** on 2026-11-19 the PO asked to review every v0.2.0 document, and whether any v0.1 document was still waiting for review.
- **Alternatives discarded:** reviewing only the spec and the Brief (the earlier decision): the README, store texts and reports are what the public reads first.
- **Consequences:** review rounds are added to the release order (spec §6.1); a document is frozen while the PO reads it. Internal or supporting files (`decisions.md`, `STATUS.md`, `BACKLOG.md`, `docs/methodology_notes.md`, `docs/research/`) are not reviewed as documents; the privacy pass (NFR-17) covers them.

---

### 2026-11-19 — Revision of The PO reviews every v0.2.0 document

- **Status:** active; partly superseded: `STATUS.md`, `BACKLOG.md` and the agent definitions are private files, not published — see 2026-11-22 — Working files kept private
- **Decision:** the earlier entry of the same day is revised: the PO reviews **every document that becomes public**, not only those v0.2.0 produces or changes. That includes the files the earlier entry left to the privacy pass (`decisions.md`, `STATUS.md`, `BACKLOG.md`, `docs/methodology_notes.md`, `docs/research/`, `CLAUDE.md`, agent definitions, test fixtures, store texts). The producer keeps track so that none is missed, and nothing is published until every public document has been reviewed in the version that gets published. How to track it and how to reduce the volume are proposals to the PO (same day).
- **Context:** on 2026-11-19, right after the earlier entry, the PO asked to review every document that becomes public, and for the producer to make sure none is missed.
- **Alternatives discarded:** leaving internal files to the privacy pass (the earlier entry): the PO wants to read everything the public will see.
- **Consequences:** a release gate is added to the v0.2.0 spec (NFR-24). Files that change often (`decisions.md`, `STATUS.md`) are reviewed last, just before publication. Source code and standard licence texts are not documents in this sense (producer's reading, stated to the PO).

---

### 2026-11-19 — Revision of Release signing: no F-Droid signature

- **Status:** active
- **Decision:** the entry "Release signing: one key for every channel, reproducible builds for F-Droid" stands, except for its fallback, which is reverted. F-Droid never signs Glosa with its own key. If the build does not reproduce after one day of work, v0.2.0 is published on GitHub anyway; the F-Droid inclusion request waits until the build reproduces. The producer logs that as a gap and keeps working on reproducibility in a v0.2.x.
- **Context:** the release research (`docs/research/release_2026-11-19.md` Q3) found that F-Droid's merge-request template warns that an app F-Droid has signed with its own key cannot move to the developer's key later. The fallback would have been permanent: F-Droid users could never move to the GitHub or Play builds without uninstalling and losing their comments. The producer explained this to the PO in plain terms and proposed delaying the F-Droid request instead; the PO agreed (2026-11-19).
- **Alternatives discarded:** keeping the fallback: Glosa reaches F-Droid sooner, but the one-key rule breaks for good.
- **Consequences:**
  - Only the F-Droid request can slip; the GitHub release keeps the date rule of decisions.md 2026-11-19 — v0.2.0 release details. If it slips past 2026-11-30, SC6 is not met on time and the v0.2.0 verification report says so; SC6 is not reworded.
  - Brief R7 and PD7, and the v0.2.0 spec (US-16, US-17, release step 10) are updated.

---

### 2026-11-19 — PO review of public documents: phone copies, review log, volume

- **Status:** active; partly superseded: the review log is a private file — see 2026-11-22 — Working files kept private
- **Decision:**
  - **Phone copies:** files keep their names in the repository. The copy the producer sends to the PO's phone gets the prefix `glosa_` (for example `glosa_v0.1_spec.md`), so files from different projects do not mix in the phone's downloads. The content is identical, so the fingerprint in Glosa's export matches the repository file; the producer ignores the prefix when reading an export.
  - **Review log:** `docs/verification/document_reviews.md`, public, one row per review: date, file, the fingerprint the PO reviewed (the `sha256` in Glosa's export), number of comments and how the review was done. Before publication, a script compares each public document with its latest row; if the file changed after the review, the producer sends it to the PO again. When the producer applies a PO comment and shows the new text in the chat, and the PO approves it, that counts as a review of the change: a row with the new fingerprint and "change shown in chat" (producer's reading, stated to the PO). The PO can ask for a full re-read instead.
  - **Less to read:** `docs/fixtures/perf_40k.md`, built from copies of old documents, is replaced with made-up text, so it needs no review beyond its header line. In `CLAUDE.md` the PO reviews the project section at the top; the rest is the PO's own SDD template, unmodified. `decisions.md` and `STATUS.md` change every day, so they are reviewed last, just before publication.
- **Context:** on 2026-11-19 the PO doubted it was worth putting the project in the file names, since the files are downloaded to the phone, where files from different projects can mix; and asked the producer to make sure every document is reviewed. The producer proposed the three points above; the PO agreed (2026-11-19).
- **Alternatives discarded:** renaming the files in the repository: it breaks many cross-references, and inside the repository the folder already names the project. A private checklist: it would not show the review publicly and would not catch a change made after the review.
- **Consequences:**
  - NFR-24's verification method is the review log and the script, built in v0.2.0.
  - The v0.1 performance result (NFR-08, 61–94 ms) was measured on the old fixture; the v0.2.0 regression run measures the new one.
  - The prefix for phone copies is a candidate learning for the method (`docs/methodology_notes.md`), since other projects can do the same.

---

### 2026-11-19 — PO decisions on the v0.2.0 spec review

- **Status:** active
- **Decision:** the producer's defaults for the ten questions left by the spec-reviewer triage of the v0.2.0 spec and the Brief are confirmed:
  1. **Commit history (Brief PD9):** deferred. It is decided after baseline and before the security audit, so that the audit checks the history that gets published; the release order moves that step before the audit. NFR-17 gets a pass criterion for each option.
  2. **Who signs:** the producer builds the release APK unsigned; the PO signs it in their own terminal with `apksigner` from build-tools 34, through a script that asks for the passwords. No file stores them, and the build has no signing settings.
  3. **Third-party licences (FR-37):** Should → Must, with each library's copyright notice, because the BSD-2-Clause and MIT licences of commonmark-java and autolink-java require the notice in binary distributions.
  4. **Review log rules (NFR-24):** a document read without comments is logged with the fingerprint of the copy the producer sent, once the PO says "read, no comments" in the chat (Glosa cannot export without comments, v0.1 FR-23). The log itself is exempt from the comparison; the PO reads it in the last round, and later rows are shown in the chat. Documents finished at the gate (verification report, audit report, README results) get their last change shown in the chat. "Public document" covers every published file except source code and standard licence texts: Markdown files, store texts, screenshots and the store icon (images are sent to the PO in the chat). After publication, only reviewed content is pushed to GitHub; in practice, one push per version.
  5. **Date over Shoulds:** the date moves before any improvement is cut; a Should is cut only if the PO decides it.
  6. **Calendar:** the release order gets target dates from 2026-11-20 to 2026-11-30. The PO's reading of every public document runs alongside, 30–40 minutes a day.
  7. **Links:** dialog D4 before every link; only `http`, `https` and `mailto` are opened; for `mailto` only the address is passed and every other part (subject, body, attachments, copies) is dropped; D4 shows a host with non-ASCII letters in its ASCII form (`xn--…`) and makes invisible or direction-changing characters visible; links go only to apps that declare they can browse (`CATEGORY_BROWSABLE`).
  8. **Audit additions:** hostile documents (very deep nesting, huge tables, very long lines, many links) must not crash or freeze the app; Gradle dependency verification with SHA-256 checksums is switched on.
  9. **Small behaviour:** the privacy statement adds "unless you export or share them"; the in-app text size applies to the document, the comment list and the comment editor, not to bars, menus or dialogs; with no comments, the comment list has no ⋮ menu. The cold-start flash of the phone's theme (spec §7) is accepted.
  10. **Provider and goals:** the provider is named only in the four project documents (decisions.md 2026-11-19 — PO review of the Brief: four documentation conventions); verification and research records become provider-neutral too, keeping source URLs, quoted identifiers and the names of third-party products (producer's reading, stated to the PO). File names and paths (`CLAUDE.md`, `.claude/`) stay. The Brief gets a goal G6, Published, measured by SC6.
  
  The product choices the spec already made are confirmed with this entry: D4 on every link and the `http`/`https`/`mailto` allow-list (point 7); FR-08, FR-21, FR-27, FR-28 (as changed) and NFR-23 as Shoulds; the security audit scope of NFR-16, which the PO accepted on 2026-11-19.
- **Context:** spec-reviewer (2026-11-19) reported 44 findings on the v0.2.0 spec and the Brief, 5 of them blockers. The producer applied the editorial ones and sent ten questions with a default each. The PO agreed to each (2026-11-19), and accepted the calendar, adding that they had to read everything (read as: the PO reads every public document, with no further reduction).
- **Alternatives discarded:** listed per question in the message to the PO: deciding PD9 before baseline; the PO running the signed build, or the agent's build reading a password file; FR-37 left as a Should; a one-word comment to make zero-comment reviews exportable; Shoulds moving to a v0.2.1; moving the date now; links without confirmation; leaving the provider in the records.
- **Consequences:**
  - The Brief and the v0.2.0 spec are updated (PD9 note, G6, R12, regulatory constraint; NFR-13, NFR-16, NFR-17, NFR-24, FR-11, FR-33, FR-37, FR-40, texts AB1 and D4, release order with dates). MoSCoW becomes 27 Must, 5 Should of 32.
  - "Release signing": its consequence that the build reads signing data from a file no longer applies.
  - The spec and the Brief then go to the PO for a full reading before baseline.

---

### 2026-11-19 — Baseline of the Brief and the v0.2.0 spec

- **Status:** active
- **Decision:** the Brief and `docs/v0.2_spec.md` reach baseline on 2026-11-19, a day ahead of the calendar (spec §6.1 step 1).
- **Context:** after the spec-reviewer triage and the PO's answers (decisions.md 2026-11-19 — PO decisions on the v0.2.0 spec review), the producer sent both documents to the PO's phone with a summary of what had changed. The PO saw little change from what they had already commented, and called both documents read without comments (2026-11-19). Read as: both documents read, no comments, baseline approved; the producer stated this reading to the PO. The review log records the answer.
- **Alternatives discarded:** waiting for 2026-11-20 as planned: nothing was left to change.
- **Consequences:** both documents are frozen; changes from now on follow the gap procedure of `CLAUDE.md`. The work moves to the app changes (spec §6.1 step 2). The pending work is committed now, as the PO asked (commit at the v0.2.0 spec baseline).

---

### 2026-11-19 — Gap detected: message ID M5 is already used by the code

- **Status:** active
- **Decision:** classification (a), the spec was wrong. The v0.2.0 spec goes back to messages M6 (only web and email links) and M7 (no app can open the link), and its texts table lists M5 as the v0.1 message for a comment file saved by a newer version of Glosa. In the same edit, the Spanish step text ST1 says "archivo", like the "Abrir archivo" button it refers to.
- **Context:** the spec-reviewer triage renumbered M6 and M7 to M5 and M6 because no document defines M5. Starting the app changes, the producer found that the v0.1 code names that newer-version error `msg_m5` (v0.1 spec §3.3 calls it "an error" without an ID). The renumbering would have given M5 two meanings.
- **Alternatives discarded:** renaming the string in the code: the spec should describe the existing message, not hide it.
- **Consequences:** the change is shown to the PO in the chat and logged in the review log with the new fingerprint (NFR-24).

---

### 2026-11-19 — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9)

- **Status:** active; point 2 partly superseded: the README no longer mentions `STATUS.md`, which is a private file — see 2026-11-22 — Working files kept private; point 6 partly superseded: older file versions were rewritten on 2026-11-21, and the private working files leave the history on 2026-11-28 — see 2026-11-21 — Gap detected: older file versions in the history name other projects and the PO's phone; 2026-11-22 — Working files kept private
- **Decision:**
  1. **README as the summary.** The README is where a visitor gets the essentials and finds the right document: what Glosa is, a 10-minute reading path, a "My role" section that says what the PO did and what the AI agent did, and the results against the success criteria.
  2. **Operational notes out of the public files.** Emulator paths, the debug keystore fingerprint, the terminal session setup and the naming rules move from `STATUS.md` and `CLAUDE.md` to the producer's memory, outside the repository. The README says in one line that `STATUS.md` is the agent's working state between sessions. The PO agreed to the question "remove them, or explain `STATUS.md` in the README"; read as both, and stated so to the PO.
  3. **The problem is measured.** Two document reviews by chat and two in Glosa are timed: minutes, messages, comments, all per 1,000 words. One week after v0.1 (2026-11-25), the documents reviewed with Glosa are counted. Both results go to Brief §1.
  4. **Atomic requirements.** Compound requirements of the v0.2.0 spec are split into one behaviour each, and the project's process requirements move to a release checklist. The spec is at baseline, so this follows the change procedure, with the PO taking part in the rewrite.
  5. **Verified sources.** The research figures the Brief uses are checked against their primary sources before publication (`CLAUDE.md` — External citation verification).
  6. **PD9 resolved: the history is published as it is.** Only commit messages are rewritten: the other project's name in the first commit goes. Authorship, dates and content stay. The commit hashes quoted in documents and the `v0.1.0` tag are updated, and the README says that messages were rewritten. The session-link lines and the date were settled the same day (next entry).
- **Context:** preparing the repository for publication (Brief G6), the producer proposed these points to the PO on 2026-11-19. PO answers: yes to the README, which should be a kind of summary; operational notes agreed; measuring welcomed, and on usage: count how many times the PO used the app, and on how many documents, one week after v0.1; requirements: reasonable, the PO wants to take part, and the documentation stays aimed at the machine understanding it, deterministic and unambiguous, since it feeds the build; PD9 agreed; sources: verify them.
- **Alternatives discarded:** rewriting authorship or spreading the dates of the history: the log and the verification report quote the history, and a rewrite of that kind would contradict them. Shorter specs with less precision: the specs feed the build, so they stay deterministic; length goes down by moving rationale to this log and process items to the checklist, not by loosening requirements.
- **Consequences:**
  - The v0.2.0 spec and the Brief open for revision: atomic requirements and release checklist, Brief §1 data, PD9 resolved, research figures as verified. Both go back to the PO for a full reading in Glosa before the new baseline, and the review log records how long the reading took. This happens before the verification report (spec §6.1 step 9), because that report quotes requirement IDs.
  - Rewriting the history changes every later hash, so the earlier it is done, the fewer quoted hashes need updating; the old history is kept as a local bundle outside the repository.
  - `CLAUDE.md` says "short Brief" instead of "one-page Brief".

---

### 2026-11-19 — Publication readiness: PO answers on notes, FR-11, commit trailers, history rewrite, template

- **Status:** active; point 5 refined: the README says the template is reproduced in `CLAUDE.md` — see 2026-11-23 — Final review of the public documents before publication
- **Decision:**
  1. **Analyst's notes:** a separate one-page document written by the PO: the decisions that matter and why, where the PO corrected the agent, and what the PO would do differently. Any language; a Spanish text is published with the agent's translation, marked as such.
  2. **FR-11:** the PO rewrites it as atomic requirements, with the producer's guidance. The producer does the heavy lifting: it lists the behaviours FR-11 mixes and what the code and tests do for each, then turns the PO's split into EARS wording and checks it. The PO decides the split and the wording.
  3. **Commit trailers:** `Co-Authored-By` stays on every commit. The session-link lines leave the history and are no longer added.
  4. **History rewrite, done 2026-11-19:** commit messages only. The 37 session-link lines were removed. The names of other projects were removed from two messages: the first commit, and the first SC2 round, which named the project reviewed in it. Trees, authors and dates are unchanged (checked commit by commit), and the `v0.1.0` tag was moved to the rewritten commit. The four commit hashes quoted in `STATUS.md` and `docs/verification/v0.1_verification.md` were updated. A bundle of the old history is kept outside the repository.
  5. **SDD template:** it is not public, and the PO is not sure it will be. The README names it without a link; a link is added if it is ever published.
- **Context:** the PO answers 2026-11-19: yes to 1; 2 agreed, with the producer's guidance and help, since the point of working with AI is that it does the heavy lifting and the person does the thinking; yes to 3 and 4; 5: the template is not public, and the PO is not sure it will be. Point 5 is read as "name without a link"; the producer stated this reading to the PO. Removing the second project name goes beyond the first commit that decision 2026-11-19 (Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9), point 6) names, under the same rule (no other project names in commit messages).
- **Alternatives discarded:** removing `Co-Authored-By` as well: the history would hide how the project was built, which the README states openly. Leaving the history rewrite until 24 November: every commit made before it would have quoted hashes that change.
- **Consequences:** from now on, commits end with `Co-Authored-By` only. The README says that commit messages were rewritten on 2026-11-19 and why.
- **Resolution (2026-11-22):** (1) the analyst's notes are written by the PO after the v0.2.0 release, and the README links them then; the release week is already full. The PO chose this default on the producer's question.

---

### 2026-11-19 — Source check of the Brief: the build decision holds; Brief corrected

- **Status:** active
- **Decision:**
  1. The decision to build Glosa (decisions.md 2026-11-18 — Build the app instead of using an existing review route) holds after the source check.
  2. The Brief is corrected in the revision already open: §1 "Existing options", risk R8 and the privacy line on "Open with". The producer showed the PO the new §1 in the chat before applying it, and the PO approved it (2026-11-19).
- **Context:** the source check (`docs/research/source_check_2026-11-19.md`) found Brief §1 wrong. Two of the 9 F-Droid apps the alternatives research had listed as having no passage comments do have them: Readwide keeps notes and highlights with source line numbers but exports them only inside a full app backup, and LxReader exports comments with a percentage position. The F-Droid review figure in R8 is confirmed (median 45 days, 44.7 unrounded, not 43), and the window the release report gives for it is wrong. The producer's reading: none of these apps returns the comments to an agent as a readable file with source line and exact quote, which is the need in Brief §2, so the argument of §1 changes from "no app lets the reviewer comment" to "no app returns the comments to the agent". The PO agreed to both questions (2026-11-19).
- **Alternatives discarded:** using Readwide: its notes keep source lines, but they leave the app only inside a JSON backup of the whole app, so the agent would need a converter and the reviewer an extra step each round. Leaving §1 as it was: it is false, and the repository becomes public.
- **Consequences:** the Brief's status goes to review until the new baseline. The research reports keep their text, with a correction note in the header. A learning for the retro: an agent's "checked, nothing found" needs the same primary-source check as a figure.

---

### 2026-11-20 — The spec holds only what the app does or has

- **Status:** active
- **Decision:**
  1. A version spec holds only what the app does or has. The work the project does to publish moves to a release checklist, `docs/release_checklist.md`: checks and deliverables, each with its check and pass criterion, all mandatory, without MoSCoW. Test for every item: "is this something the app does or has, or something we do?"
  2. From the v0.2.0 spec: NFR-14 to NFR-20, NFR-24 and story US-18 move to the checklist as RC-02 to RC-09. NFR-13 splits: the signature stays as NFR-13, and the procedure (key, tool, script, who signs) becomes RC-01. NFR-16 splits: the audit becomes RC-04, and its check that hostile documents neither crash nor freeze the app becomes NFR-25, because that is app behaviour. The order of work (§6.1) and the release notes of §7 move too. MoSCoW becomes 20 Must and 5 Should of 25 (80 %).
  3. The rule is applied consistently: it is written in `CLAUDE.md` (working norms, with "one requirement, one behaviour") for the producer, and in the `spec-reviewer` agent's checks for the independent review.
- **Context:** the producer proposed the checklist as part of the revision (decisions.md 2026-11-19 — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9), point 4). The PO did not follow the first explanation (why the signature splits) and asked for a simpler one. After it, the PO agreed that the spec holds only the app's things, found the issue well located, and asked that the agent look for it consistently. Read as approval of the rule and of the producer's classification. The checklist goes in its own file, as the producer recommended; asked again, the PO confirmed it, since putting the list in the spec would lower the spec's quality.
- **Alternatives discarded:** moving only the items an outside reading named (the audit, privacy pass, README, GitHub release and document review): a list without a rule cannot be applied the same way next time. A checklist section inside the spec: the spec would still mix the two kinds, and the checklist is meant to serve later releases.
- **Consequences:** old IDs stay as note lines in the spec, pointing to their RC item. The glossary gains "Release checklist". The review log, Brief R12 and the glossary entries for the audit, the privacy pass and public documents point to the new IDs. The verification report gives a result for every checklist item. The changed `spec-reviewer` definition loads at the next session start.

---

### 2026-11-20 — v0.2.0 spec revision: US-17 rewritten by the PO

- **Status:** active
- **Decision:** US-17 states the reviewer's goal instead of the solution: install, update and switch between any channel Glosa is published on without uninstalling or losing comments. The same-key solution stays in NFR-13. The criterion about a differently signed APK keeps only the refusal that protects the comments, as the story's error path. Its README half goes: no public user has v0.1, and the PO's own case is step 8 of the order of work. A verification note records that the switch is checked on the emulator until F-Droid publishes, then again on a real phone, with any difference logged as a gap.
- **Context:** first item of the atomic-requirements revision (decisions.md 2026-11-19 — Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9), point 4). The producer listed what was wrong and asked the PO two questions. The PO wrote the story in their own words: as a user, install and update the app from different stores (F-Droid, GitHub, Play Store) without uninstalling it or losing comments or review progress. The PO also asked to document that the emulator stands in for a real phone, in case the two differ. The producer edited the English, wrote "any channel it is published on" instead of naming Google Play, and showed the result; the PO approved it (2026-11-20).
- **Alternatives discarded:** naming Google Play in the story: Play is a Won't for v0.2.0 (reconsider after F-Droid, decisions.md 2026-11-19 — Public release), so the criterion could not be checked in this version. The release key already serves Play later, through Play App Signing with an uploaded key.
- **Consequences:** RC-07 (README) needs no note about uninstalling v0.1.

---

### 2026-11-20 — v0.2.0 spec revision: links inside a commented passage

- **Status:** active
- **Decision:**
  1. FR-43 splits in two: a tap on a link inside a commented passage (FR-43), and a long press on any link (FR-44). Both sit with the other link requirements and trace to US-13. The reference to FR-15 stays inside FR-43, at the PO's request, as help for the build.
  2. Option B: when the reviewer taps a link inside a commented passage, dialog D4 also offers "Show comments". Today a passage that is entirely a link cannot show its comments by touch, only from the comment list. This is new app behaviour, added within the open revision.
  3. The PO revisits the rule "one requirement, one behaviour" after v0.2.0 (BACKLOG.md).
- **Context:** the producer showed what FR-43 mixes and asked three questions. The PO asked how comments on linked text are edited; the producer found the gap (no part of such a passage can be tapped) and gave two options: (a) document it and use the comment list, recommended for v0.2.0; (b) a "Show comments" action in D4. PO answers 2026-11-20: two requirements, on the producer's reasoning, with the rule to be revisited after v0.2.0, since the PO is not convinced by it; option B, for a better user experience and so that the app adds no friction to its most basic operations; and the FR-15 reference stays, so that the build does not lose its way.
- **Alternatives discarded:** one requirement for all link behaviour: a partly met requirement cannot be reported in the verification. Option (a): it works, but the comment, the app's core object, could not be reached from the text.
- **Consequences:** the exact wording of FR-43 to FR-45 and of D4 went to the PO before it was applied, with two design details from the producer: the action appears whenever the link lies in a commented passage, and a link Glosa does not open shows the comments there instead of M6 (FR-45). The PO approved it (2026-11-20). Implemented the same day: a pure tap decision (`LinkTap`, unit test), the third action in D4, an instrumented test of FR-43 to FR-45, and D4 added to the NFR-09 accessibility test; all instrumented tests pass on the Android 16 emulator. The change needs new texts (English and Spanish), a test and an emulator check, within the app slot already finished ahead of time; the date does not move.

---

### 2026-11-20 — v0.2.0 spec revision: FR-11, first answers

- **Status:** active
- **Decision:**
  1. Two behaviours the code has and the spec did not state are written into the spec: the scheme and host are shown and opened in lower case, and a `mailto` link with more than one address is not opened (it joins the list of FR-41).
  2. Principle for links that could deceive: Glosa does not decide for the reviewer, but makes sure the decision is informed. It applies to addresses with a user part before the host (`https://google.com@other-site.com` goes to other-site.com), a gap the producer found while listing what FR-11 mixes. The exact behaviour goes back to the PO.
- **Context:** the producer drafted FR-11 split into six requirements and asked three questions. PO answers 2026-11-20: the undocumented behaviours are written in, since the spec must be as deterministic and unambiguous as possible; on the user part, the PO leaned to the option of maximum security, (c), while asking that the user always keeps the choice, as an informed decision. Option (c) refuses such links, which leaves the reviewer no choice; the producer pointed out the tension and proposed a warning in D4 instead. The PO also proposed grouping the link requirements in three concepts (opening a link, email links, validation and presentation), and noted that FR-11 partly repeats what the spec already says elsewhere; both are answered in the chat.
- **Alternatives discarded:** removing the two behaviours from the code: they make the address easier to read and refuse an ambiguous case; the spec should describe them.
- **Consequences:** FR-11 is finished once the PO answers on the grouping and on the warning.
- **Resolution (2026-11-20):** the PO asked whether validation and presentation should then be separate concepts, and chose the warning (option 4). FR-11 becomes FR-11 (tap: D4) and FR-46 to FR-50 (confirm, `mailto`, ASCII host, invisible characters, lower case), plus FR-51 (warning W1 naming the real host when a web address has a user part; the reviewer can still open it). FR-41 states what a well-formed address is, `mailto` with one address only. A "Links, by concept" index groups them in four concepts: opening a link, which links Glosa opens (validation), email links, how the address is shown (presentation). Dialog D4 refers to FR-47 to FR-51 instead of repeating them. MoSCoW: 28 Must, 5 Should of 33 (84.8 %); the split raised the count without adding scope. W1 implemented the same day with unit and instrumented tests; all 8 instrumented tests pass on the Android 16 emulator.

---

### 2026-11-20 — v0.2.0 spec revision: FR-40, comment list from a passage

- **Status:** active
- **Decision:**
  1. The spec states what the code already does: a comment list opened from a passage (FR-15) has no "Delete all comments" menu, because "all" would be ambiguous there.
  2. Opened from a passage, the comment list's title says so: "Comments on this passage (N)" / "Comentarios de este pasaje (N)". Before, it said "Comments (N)" with the passage's count, while the top bar showed the document's total.
- **Context:** the producer showed what FR-40 mixes and found both points in the code. PO answers 2026-11-20: yes to both, for zero ambiguity, and because the old title gave confusing information. The PO also asked whether the title and the menu should be one requirement because they fail separately; the producer explained the rule in the chat (things that can fail separately are separate requirements, so the verification can say which one fails).
- **Alternatives discarded:** keeping "Comments (N)" from a passage: two different counts on the same screen.
- **Consequences:** one new text in English and Spanish; the split of FR-40 waits for the PO's answer.
- **Resolution (2026-11-20):** after the explanation, the PO asked to implement it. FR-40 keeps the home-row menu; FR-52 is the list title (two forms) and FR-53 its "Delete all comments" menu. Implemented with an instrumented test of both titles and menus; a shared touch helper now serves the three instrumented test classes. All 10 instrumented tests pass on the Android 16 emulator. MoSCoW: 30 Must, 5 Should of 35 (85.7 %).

---

### 2026-11-20 — v0.2.0 spec revision: FR-37, third-party licences

- **Status:** active
- **Decision:**
  1. FR-37 is split in two: FR-37 is the list (every library and every other third-party material in the release APK, each with name, version and licence) and FR-54 is the entry (its copyright notice and the full text of its licence, both bundled in the app).
  2. The spec follows the app: the copyright notice is shown on the entry's licence page, not in the list. The old FR-37 put the notice in the list.
- **Context:** the last requirement of the atomic split. The producer proposed both points. PO answers 2026-11-20: two requirements, for the tests, though one would also have done; and the spec follows the app. The PO's doubt is logged as evidence for the backlog item "Revisit the rule 'one requirement, one behaviour'".
- **Alternatives discarded:** one requirement, as the PO said would also work: the list and the entry fail separately and are tested separately. Changing the app to show the notice in the list: longer rows for no gain, since the notice belongs with the licence text it goes with.
- **Consequences:** US-11 gets one criterion for the list and one for the entry. The Third-party licences and Licence text views say where the notice is shown. FR-37's verification claimed a test that did not exist (the list covers every library of the dependency report); an instrumented test now checks it. The bundled-files note refers to release checklist RC-02 instead of the moved NFR-14. MoSCoW: 31 Must, 5 Should of 36 (86.1 %). The atomic split of the v0.2.0 spec is finished; next is the PO's timed full reading of the spec, the Brief and the release checklist in Glosa, and the new baseline.

---

### 2026-11-20 — Full reading before the new baseline: how it runs

- **Status:** active
- **Decision:** the PO reads the v0.2.0 spec, the Brief and the release checklist in Glosa, one at a time, in that order. Each reading starts when the producer sends the `glosa_` copy and ends when the PO replies; the producer records both times. No "what changed" summary goes with the documents. This reading counts as one of the two reviews in Glosa for measuring the problem (minutes, and comments per 1,000 words from the export).
- **Context:** PO answer 2026-11-20: one document at a time; the time the producer sends a copy is the start, and the time the PO replies is the end; no summary. Counting it as a measured review follows from the PO setting the timing rule; read this way and stated in the chat.
- **Alternatives discarded:** sending the three documents at once; a summary of changes, which the `CLAUDE.md` baseline norm asks for: the PO declined it for a full reading.
- **Consequences:** the spec is frozen from the moment its copy is sent (fingerprint `ca685d34de29`) until the PO replies; the Brief and the checklist go out only after that.
- **Clarification (2026-11-20):** the PO sent one comment partway through, and the producer took it as the end of the reading; the PO said the reading was not finished. The reading ends with the PO's message saying it is finished; a comment sent along the way does not end it. The time spent on the chat in between stays inside the measured time.

---

### 2026-11-20 — Gap detected: lines meant to show apart are joined when rendered

- **Status:** active
- **Decision:** classified (a), the documents were wrong. Where consecutive lines must show apart (the header fields of every document, each story's title and statement, the lines of a glossary entry, the header lines of research and verification files), the line ends with a backslash, CommonMark's hard line break. Applied to 14 files, 125 lines; no word changed (checked by comparing every file with its earlier copy with the backslashes removed). Not applied to the unmodified template part of `CLAUDE.md`, the agent files' front matter, or the test fixture, whose line numbers the tests use.
- **Context:** in the PO's full reading of the v0.2.0 spec, the PO commented that the header lines were joined: either the line breaks were missing or the reader dropped them. The source has the line breaks, but in Markdown one line break inside a paragraph is shown as a space: CommonMark says so, and GitHub and Glosa both follow it. So the header read as one paragraph on GitHub too; Glosa was right.
- **Alternatives discarded:** a blank line between the lines: it works too, but turns each glossary entry into three or four paragraphs and blurs where one entry ends. Two trailing spaces: invisible, and editors strip them. Showing every line break in Glosa: it would differ from GitHub and break wrapped paragraphs in other people's documents.
- **Consequences:** the changed public documents need their new version reviewed (RC-09); the v0.2.0 and v0.1 spec changes were shown in the chat. Whether this becomes a working norm in `CLAUDE.md` is asked to the PO.
- **Freeze slip:** the producer applied the fix to the spec while the PO was still reading it (see the clarification in the previous entry). Only line ends changed and every line keeps its number, so the PO's copy and comments still match the file line by line; the PO goes on with the copy already open.
- **Resolution (2026-11-20):** the PO agreed to make it a norm. Added to the project's working norms in `CLAUDE.md`.

---

### 2026-11-20 — Full reading of the v0.2.0 spec: PO comments

- **Status:** active
- **Decision:**
  1. Comment 1 (header lines joined): see 2026-11-20 — Gap detected: lines meant to show apart are joined when rendered.
  2. Comment 2: US-11 gets one criterion per link: Source code opens the repository's page on GitHub, Report a problem opens its issues page, where the problem is reported as an issue (it needs a GitHub account). FR-38 is split into FR-38 (Source code) and FR-55 (Report a problem), since the two can fail separately. Release checklist RC-08: issues enabled, and a test issue must reach the PO as a notification before the repository becomes public.
  3. Comment 3: US-12 names the three steps: "the three steps of a review (open a file, comment on a passage, export the comments)".
- **Context:** PO comments on the spec copy `ca685d34de29`: where the link leads, and how the developers learn of reported issues; and what the three steps are for (the PO assumed: to start reviewing and commenting). The PO agreed to both proposals (2026-11-20). On comment 2 the PO asked whether there is an alternative for people without a GitHub account, since creating an account, or even signing in, is friction that can stop someone from giving valuable feedback. The alternatives go to the PO as a question. On the reading time: about 20 minutes of reading, not continuous.
- **Alternatives discarded:** keeping FR-38 as one requirement for both buttons: against the rule "one requirement, one behaviour".
- **Consequences:** MoSCoW 32 Must, 5 Should of 37 (86.5 %). Measured review (Glosa): 6,372 words, about 20 minutes, 3 comments (0.47 per 1,000 words).

---

### 2026-11-20 — Reporting a problem without a GitHub account

- **Status:** active
- **Decision:** the way to report a problem without a GitHub account is a "Report by email" row in About that opens a `mailto` link to an address only for Glosa (option B). It is not in v0.2.0: it goes to the backlog, and the spec's Won't list says so. v0.2.0 keeps Report a problem on GitHub issues only (FR-55).
- **Context:** the PO, on comment 2 of the spec reading: GitHub needs an account, and creating one, or even signing in, is friction that can stop someone from giving feedback. The producer noted that Glosa has no network permission, so any channel is a link to another app, and proposed three options. The PO chose B and put it in the backlog (2026-11-20). Read as: B is the chosen design, deferred past v0.2.0; stated in the chat.
- **Alternatives discarded:** a web form without an account (C): a third party would collect the reports, against the app's privacy line, and it is one more account to manage. Email in v0.2.0: the address must be created and checked before the 25 Nov store texts and screenshots, and the PO chose to keep scope.
- **Consequences:** a new Won't row in the v0.2.0 spec (section 2.4); backlog item "Report a problem by email, without a GitHub account" with the open questions (mailbox or alias, spam).

---

### 2026-11-20 — Revision closed: v0.2.0 spec baseline

- **Status:** active
- **Decision:** the revision opened 2026-11-19 is closed without more reading rounds. The v0.2.0 spec is baseline 2026-11-20: the PO read it in full in Glosa the same day. The Brief's full reading stops; the Brief goes to baseline once the PO has seen, in the chat, the four changes not yet shown word for word (R8, R12, the privacy line, PD9). The release checklist stays in review: it is a public document, so the PO reads it before publication with the other public documents (RC-09).
- **Context:** during the Brief's reading on 2026-11-20, the PO asked to close the revision: the documents were refined, there had been few comments, and the PO saw no point in so many review cycles. The spec reading gave 3 comments in 6,372 words. The producer flagged that four Brief changes had never been shown word for word, and pasted them in the chat so that one answer closes the Brief.
- **Alternatives discarded:** finishing the timed readings of the Brief and the checklist: the PO sees no value in more rounds. Baselining the Brief without showing the four changes: its baseline would cover text the PO had not seen.
- **Consequences:** the Brief's reading is not a measured review; the second measured review in Glosa is still to do, on another document. After the Brief's baseline: the docs commit, then the code commit.
- **Resolution (2026-11-20):** the PO approved the four Brief changes. The Brief is baseline 2026-11-20, and the spec's Brief reference says so.
- **Resolution (2026-11-22, recorded 2026-11-23):** the PO read the release checklist in the chat, in six pieces, as the second timed chat review of Brief §1 (about 9 minutes, one comment). After the comment was applied, a summary added at the top and six outdated passages fixed, the PO approved it: the release checklist is baseline 2026-11-22 (RC-09's review log).

---

### 2026-11-21 — spec-reviewer report of 2026-11-20: PO decisions, round 1 of 3

- **Status:** active
- **Decision:** (1) US-16 leaves the spec: submitting Glosa to F-Droid is project work, so it becomes release checklist item RC-10, passed when F-Droid's metadata checks run clean, its test build passes and the inclusion request is submitted. (2) US-15 stays with app-only criteria: its goal becomes installing Glosa without F-Droid and knowing it is genuine; Glosa installs on Android 8.0 or later without a permission request; its certificate is the published one (NFR-13); an APK signed with another key does not install over Glosa. The release page and README criteria stay in RC-07 and RC-08. (3) The producer finishes the split into one behaviour per requirement (the requirements the reviewer listed: FR-08, FR-10, FR-28, FR-31, FR-33, FR-41, FR-43, NFR-09, NFR-21, NFR-22) and shows all the drafts in the chat at once for one approval; app behaviour does not change. (4) A Must share above the template's 80 % warning line (86.5 %, higher after the split) is accepted: it rises because requirements were split, not because scope grew; the spec's MoSCoW paragraph gives the recount.
- **Context:** spec-reviewer ran on 2026-11-20, after the spec's baseline, on the spec, the release checklist, the Brief and the glossary. It reported "ready after fixes": 4 blockers, 26 should-fix findings, 12 suggestions. Blockers: no single definition of an openable link (FR-43 against FR-45, FR-11 against FR-41); US-16 and most of US-15 are project work; the split is unfinished; trace failures (terms missing from the glossary, requirements with no view). The producer sends the PO twelve questions with defaults in three rounds, plus the two open since 2026-11-20 (dependencies, Docker). The PO accepted all of round 1 (2026-11-21).
- **Alternatives discarded:** keeping US-16 with criteria that stop at what the project controls (still project work, against decisions.md 2026-11-20 — The spec holds only what the app does or has); moving US-15 out entirely (it holds app behaviour: installing without permissions, the signature); cutting Musts to get under 80 % (the date moves before scope, and a Should is cut only by the PO).
- **Consequences:** the spec, baseline 2026-11-20, is revised after its baseline; the reviewer should have run before it. All changes (these decisions, rounds 2 and 3, the editorial fixes, the openable-link definition among them, since the code is right) are applied in one pass and shown to the PO in the chat as a change list; the spec gets a new baseline when the PO approves it. US-17's dependency on US-16 becomes RC-10.

---

### 2026-11-21 — spec-reviewer report of 2026-11-20: PO decisions, round 2 of 3

- **Status:** active
- **Decision:** (5) NFR-25: a hostile document that Glosa refuses with a clear message, without a crash and without an "app not responding" dialog, passes; the made-up hostile documents are listed with their sizes, and one verification method is chosen. (7) Three properties the app has move from release checklist RC-04 (3) to the spec as NFRs: nothing is written to the system log; the release build is not debuggable; from other apps, Glosa accepts only what opening a file needs. RC-04 (3) keeps checking them. The code meets all three today (no log calls; only the main activity is exported). (12) The privacy statement AB1 mentions links, adding "Links you open are opened by another app." / "Los enlaces que abras se abren en otra app." (6) FR-49, invisible characters in a link: pending the security analysis the PO asked for.
- **Context:** round 2 of the questions from the spec-reviewer report (decisions.md 2026-11-21 — spec-reviewer report of 2026-11-20: PO decisions, round 1 of 3). The PO, 2026-11-21: 5 and 7 agreed; AB1 yes, since the app has to be honest; FR-49 agreed, but only after a careful analysis of what it means for security and whether the reviewer should be warned, since links with hidden letters sound suspicious.
- **Alternatives discarded:** NFR-25 passing only if the document opens (a refusal with a message protects the reviewer just as well); keeping the app properties in the checklist only (against decisions.md 2026-11-20 — The spec holds only what the app does or has); AB1 unchanged (it would say that everything stays on the phone, while a link the reviewer opens leaves Glosa).
- **Consequences:** applied in the one-pass change list with rounds 1 and 3.
- **Resolution (2026-11-21):** (6) after the producer's security analysis in the chat (decisions.md 2026-11-21 — Gap detected: a link's host is checked more loosely than FR-41 says), the PO chose to warn and leave the choice to the reviewer. When an address contains hidden characters, D4 shows a new warning, W2, above the address, and the reviewer can still open it or cancel; the opened address keeps the characters as written, since removing them would open something other than what the document says. Proposed W2 text, shown in the change list: "Careful: this link has hidden characters, shown as <U+…>. Normal links do not have them." / "Cuidado: este enlace tiene caracteres ocultos, marcados como <U+…>. Los enlaces normales no los llevan." The set of hidden characters is defined in the spec by Unicode properties (general categories Cc, Cf, Zl, Zp, and Zs other than the space; Default_Ignorable_Code_Point), the producer's default for question 6b, which the PO did not answer; read as accepted and stated in the chat. The PO later read it in the spec's changes-only copy, with no comment on it. Discarded: refusing such links (an agent's slip would leave the link useless until fixed) and removing the characters before opening (the opened address would differ from the document).

---

### 2026-11-21 — Gap detected: a link's host is checked more loosely than FR-41 says

- **Status:** active
- **Decision:** classification (a), implement differently. FR-41 requires "a valid host name" without defining it, and the code accepts any host the ASCII conversion (IDNA) accepts, `\` and `%` included. Browsers read `\` in the host part as `/` and decode `%xx` in a host, so D4 can show one site while the browser opens another: `https://attacker.example\.bank.example/` shows a host ending in `bank.example` and opens `attacker.example`. FR-41 will define a valid host exactly (a domain name in ASCII form, an IPv4 address as four decimal numbers, or an IPv6 address in brackets), a web address with `\` before its path is refused with M6, and the code and its tests follow.
- **Context:** found 2026-11-21 by the producer while analysing, at the PO's request, the security of links with invisible characters (round 2, question 6). Checked on the JVM: `IDN.toASCII` returns `evil.example\.bank.com` and `bank.com%2eevil.com` unchanged. The spec-reviewer of 2026-11-20 had flagged the undefined "valid host" as editorial. Also found: FR-49's check (Unicode categories Cc and Cf) misses invisible characters of other categories, such as U+3164 (Hangul filler), U+FE0F (variation selector), U+034F, U+2800 and non-ASCII spaces such as U+00A0.
- **Alternatives discarded:** leaving it to the browser: D4's promise, the address as it will be opened (FR-11), would be false for these links.
- **Consequences:** the spec change goes in the one-pass change list; the code and tests follow before the release build (25 Nov), and the RC-04 audit checks links again. The invisible-character set is settled with question 6.

---

### 2026-11-21 — spec-reviewer report of 2026-11-20: PO decisions, round 3 of 3

- **Status:** active; point 9 partly superseded: the PO's words are no longer quoted in public files — see 2026-11-22 — Public records state the PO's decisions as facts
- **Decision:** (9) Personal data in public files: the PO's GitHub user name may appear (it is already in the application ID and the addresses); the PO's quotes and reading times stay, as the PO's own words and the evidence of the method; the phone model is replaced by "the PO's phone", with no model and no Android version (the v0.1 verification report twice, `docs/research/export_file_2026-11-18.md` once). RC-05 says so. (10) GitHub private vulnerability reporting is switched on, and a `SECURITY.md` explains how to use it (RC-08). The PO asked to do everything possible for security, so the change list adds the security features GitHub offers free for public repositories as release checklist checks, for the PO's approval. (11) The PO's reading of the v0.1 verification report on 2026-11-21 counts as the second measured review in Glosa (about 5 minutes, 992 words, 0 comments), and Brief §1 gets one line saying the measurement is under way and when its result is published. Which documents the two chat reviews use is pending: the PO asked whether the release checklist and the README are better read in Glosa. (12) Assumptions about public users go into the Brief, drafted by the producer: Android 8.0 or later; installed from GitHub or F-Droid; documents from any route; the app in Spanish and English only; a GitHub account to report a problem. Choosing the app's language goes to the backlog. (13) v0.2.0 keeps Compose BOM 2026.09.00 (Compose 1.12.1) and takes lifecycle 2.11.1, a bug-fix release; other updates wait for later versions (backlog: Dependency updates after v0.2.0), except a dependency with a known vulnerability found by the RC-04 audit, which is updated before the release. (14) The release tools (fdroidserver, gitleaks, osv-scanner, MobSF) run in Docker containers, not installed on the PC.
- **Context:** round 3 of the questions from the spec-reviewer report. The PO, 2026-11-21: 9 agreed, with just "the PO's phone"; 10 of course, doing everything possible for security; 11 agreed, asking whether the release checklist and the README would not be better read in Glosa; 12 agreed, with choosing the language added to the backlog; 13 agreed, since what Glosa uses works, so updates wait for later versions; 14 agreed, as the better way. On 13, the agreement is read as accepting the item as proposed, lifecycle 2.11.1 included, and the question as the rule for later versions; stated in the chat. Checked on docs.github.com 2026-11-21: private vulnerability reporting is for public repositories; on GitHub Free, protected branches and secret scanning in a personal account's repository need it to be public.
- **Alternatives discarded:** Compose 1.13 now (a new minor version days before the release, and Glosa's anchoring depends on Compose's text selection); installing the release tools on the PC (they stay on the system, while containers are removed after use).
- **Consequences:** applied in the one-pass change list. Protected branches and secret scanning are switched on right after the repository goes public (order of work, RC-04 (6)).
- **Resolution (2026-11-21):** (11) the producer explained that the chat reviews are the comparison point (how the PO reviewed before Glosa) and proposed reading the checklist and README in Glosa and using two short documents for the chat reviews. The PO kept the plan, finding the reasoning sound. Read as: the two timed chat reviews are the release checklist and the README, as first proposed; stated in the chat.
- **Resolution (2026-11-21, lifecycle):** (13) revised: v0.2.0 also keeps lifecycle 2.11.0. Asked to confirm, the PO asked for whatever makes the app safer and more robust. The release notes of 2.11.1 (developer.android.com, 2026-11-18) list one bug fix. `LifecycleRegistry.currentStateFlow` now returns the same instance on every call; it does not mention security, crashes or leaks. Glosa's code does not use `currentStateFlow`. Every test passed on 2.11.0 on 2026-11-21. So 2.11.1 adds no safety or robustness, while any change before the release build is a risk. The rule for a dependency with a known vulnerability still applies (RC-04 (2)).

---

### 2026-11-21 — Gap detected: a received file's name can place the annotated copy outside its folder

- **Status:** active
- **Decision:** classification (a), implement differently. When the reviewer shares the annotated copy as a file (v0.1 FR-29), the app writes it to `cache/exports/` under a name built from the document's name, and that name is the display name the sending app reported, used as it came. A name such as `../../files/documents/<sha256>.json` makes the copy land in the app's document storage as `<sha256>.review.json`, which is where the comments of that document are kept, so a hostile sending app can make Glosa overwrite a document's comments. The spec gets a requirement that a received file's name is only ever shown, never used as a path (new NFR-33, round 2 question 7); the code keeps only the name's last segment, without path separators or control characters, and checks that the file it writes is inside the export folder; a test covers it.
- **Context:** found 2026-11-21 by the producer while writing round 2 question 7 (exported components and received files become NFRs) and checking the code against it. RC-04 (3) of the release checklist would have looked for it in the audit; finding it now leaves time to fix it before the release build (25 Nov).
- **Alternatives discarded:** a fixed export name such as `review.md` (the reviewer would lose the document's name in the shared file).
- **Consequences:** the code fix and its test come with the other code changes of 2026-11-21, before the release build; the audit checks received files again (RC-04 (3)).

---

### 2026-11-21 — Gap detected: Glosa opens a `file:` address that another app sends to it directly

- **Status:** active
- **Decision:** classification (a), implement differently. The manifest lets other apps open documents in Glosa only through `content:` addresses (v0.1 FR-01), but an app that names Glosa's main screen directly skips that filter, and the code opens whatever address arrives, with `ACTION_VIEW` or `ACTION_SEND`. With a `file:` address pointing into Glosa's own storage, Glosa would show its private files (the recents index, comment files) as a document and keep a copy. Nothing leaves the phone unless the reviewer exports it, but the app should never open its own files this way. NFR-32 now says that a document whose address is not `content:` opens nothing, even when the other app names Glosa's screen directly; the code checks the scheme for both actions, and a test covers it.
- **Context:** found 2026-11-21 by the producer while writing NFR-32 (round 2 question 7) and checking `AppViewModel.handleIntent` against it.
- **Alternatives discarded:** message M3 for such an address (its text speaks of encoding and size, which would mislead; legitimate apps on Android 7.0 and later do not send `file:` addresses to other apps).
- **Consequences:** fixed with the other code changes of 2026-11-21, before the release build; the audit checks it again (RC-04 (3)).

---

### 2026-11-21 — Gap detected: hostile documents freeze or close the app (NFR-25)

- **Status:** active; partly superseded: L3 lowered from 50,000 to 10,000 characters, and L5 added — see 2026-11-21 — Gap detected: the independent security review finds ways to mislead the reviewer or stop the app, Resolution on item 2
- **Decision:** classification (a), implement differently; accepted by the PO. The app refuses a document that is beyond limits it can draw in time and shows a new message, M8, with Back, keeping no copy. The limits proposed: a run of more than 50,000 characters without a space or line break; a paragraph, heading or cell with more than 1,000 inline styles; a table with more than 1,000 cells; more than 100,000 blocks. Each limit was chosen to draw in about 2.5 seconds or less on the Android 16 emulator. The PO accepted the proposal (2026-11-21), asked for the suggested solution in the backlog, and asked that the message make the problem with the file clear. So there is one message per limit, M8 to M11. Each names the limit and, except for the block count, the line of the file where it is broken, so that the author can find and fix it. A failure while rendering, such as running out of memory, gets its own message, M12, instead of M3, whose text speaks of encoding and size. The spec has the limits, FR-66, FR-67 and the texts. Drawing tables row by row goes to the backlog.
- **Context:** the new instrumented test of NFR-25 (`HostileDocumentsTest`, 2026-11-21) failed on five of its seven documents, and the run was stopped. Only deep lists passed; one line without spaces took about 105 s; the wide table kept Compose busy past the timeout; `[*` repeated ran out of memory; many links took over 10 s; deep block quotes ran for more than 7 minutes at full processor load. Many blocks did not run. Parsing is not the cause: on the JVM, every document parses and builds its render model in under 1 second. The time goes into drawing:
  - text without spaces, superlinear: 100,000 characters in 1.2 s, 300,000 in 9.2 s;
  - italic spans in one paragraph: 2,000 in 1 s, 20,000 in 73 s;
  - table cells, one read-only text field each, composed all at once: 1,000 in 2.5 s, 5,000 in 85 s, and 20,000 closed the app;
  - one-letter paragraphs: 100,000 in 1.3 s, 333,000 in 6.3 s.

  The measurements are in the producer's notes; they are repeatable with the test. commonmark-java caps block quote nesting, so the deep-quote document becomes one long text without spaces. The parsing step catches only `Exception`, so a `StackOverflowError` or an `OutOfMemoryError` while parsing would close the app.
- **Alternatives discarded:** proposed for the backlog: drawing tables row by row in the document list, which lifts the table limit. That is several days of work in the document screen, too close to the release build (25 Nov). It does not help long words, many styles or many blocks. Rejected: shortening or splitting texts for display, because comments are anchored to exact source positions in one text field per text.
- **Consequences:** the spec gets the display limits, FR-66, FR-67 and messages M8 to M12, and NFR-25 points to them. MoSCoW becomes 51 Must of 57 (89.5 %). The code renders and checks the limits before it keeps the copy. The rendering step catches every error and gives M12. Backlog: Draw large tables row by row. After the change, the `[*` document still ran out of memory: commonmark-java's tree for it takes about 120 MB, and the emulator's default heap is 192 MB. So the app now asks Android for a large heap (`android:largeHeap`, 576 MB on the emulator). Then all seven documents passed (2026-11-21), the slowest in 3.4 s.

---

### 2026-11-21 — v0.2.0 spec baseline after the spec-reviewer report

- **Status:** active
- **Decision:** the v0.2.0 spec is baseline 2026-11-21. It holds the one-pass changes from the spec-reviewer report of 2026-11-20 and the fixes for the four gaps found on 2026-11-21: link host, received file names, `file:` addresses and hostile documents.
- **Context:** the PO read the spec's changes in Glosa as a changes-only copy and finished with no comments. Two later changes, the display limits and their small edits, were shown word for word in the chat in parts A and B; the PO approved part A, then part B and the baseline. Both are logged in `docs/verification/document_reviews.md`.
- **Alternatives discarded:** another full reading in Glosa. The changes since the PO's full reading of 2026-11-20 were all read, either in the changes-only copy or in the chat.
- **Consequences:** the code follows this baseline (all tests pass, 2026-11-21). The spec's Brief reference changes once the Brief is baseline. Its four parts are being shown in the chat; part 1 was approved.
- **Resolution (2026-11-21, Brief):** the PO approved the Brief's changes in four parts shown word for word in the chat: §1 and §7, then the assumptions A7 to A10, then the risks, then the success criteria, PD10 and the status line. The PO approved each. The Brief is baseline 2026-11-21, and the spec's Brief reference says so.

---

### 2026-11-21 — Publisher name: the PO's own name

- **Status:** active
- **Decision:** Glosa is published under the PO's own name, as `docs/LICENSE` and About (AB2) already state it: on GitHub, in the F-Droid metadata, in the store texts and in the copyright line. A brand may come later, if there is more than one product or a business.
- **Context:** the release key's certificate holds a name that cannot change and that anyone can read from the APK. So the name had to be chosen before the PO creates the key on 24 Nov (RC-01). The application ID already carries the PO's GitHub user name (decisions.md 2026-11-18). The PO chose their own name for now, with a brand possible later (2026-11-21).
- **Alternatives discarded:** a brand now. Its availability would need checking first (domain, GitHub organisation, existing companies and trademarks), and it would need setting up, with little time before the key. A brand alone cannot hold the copyright; a person or a company does.
- **Consequences:** the author names on GitHub, F-Droid and the store, and the repository's owner (it can move to a GitHub organisation, with redirects), can all change later. The certificate cannot. Its fields are confirmed with the PO and then written into RC-01.
- **Resolution (2026-11-21):** the PO accepted the certificate's name `CN=Frederic Gil Gamez`, with no other fields, set by the key command. The author name in the F-Droid metadata and the store texts is the same. The name on the PO's GitHub profile is the PO's own setting. RC-01 and its technical note say so. The commits already use GitHub's private no-reply address, not a personal email.

---

### 2026-11-21 — Gap detected: FR-49's instrumented test cannot match an older phone's Unicode data exactly

- **Status:** active
- **Decision:** classification (a), implement differently (verification only; the app's behaviour does not change). The app's Default_Ignorable_Code_Point list follows current Unicode on every phone. On Android 8 (Unicode 10) the test found one difference: U+180F, added in Unicode 14, is unassigned there. The test now allows an entry the phone leaves unassigned, and still fails if the list misses a code point the phone marks. The spec's FR-49 verification text gets the same exception; the PO sees that change in the chat before it is written.
- **Context:** the regression run of every instrumented test on `glosa26` (Android 8.0), 2026-11-21. Everything else passed on Android 8. Every hostile document of NFR-25 opened within 10 s; deep lists, the slowest, took 6.0 s.
- **Alternatives discarded:** reading the list from the phone's ICU at run time. Older phones would then show fewer hidden characters, and the warning would depend on the phone.
- **Consequences:** a one-line spec change for the PO; the v0.1 regression item on `glosa26` is done for the instrumented tests.
- **Resolution (2026-11-21):** the PO accepted the change shown in the chat. FR-49's instrumented verification now reads: "the Default_Ignorable_Code_Point list matches the phone's Unicode data, except for code points the phone leaves unassigned because its Unicode version is older". The spec stays at baseline 2026-11-21.

---

### 2026-11-21 — Docker access: the PO grants it and removes it

- **Status:** active
- **Decision:** the PO starts Docker and gives the user access to it, and later takes that access away, at a time the PO chooses, following the producer's step-by-step guide. The producer runs nothing that needs `sudo` and uses Docker only while the PO has it switched on. The guide covers both steps: switching on (add the user to the `docker` group, start the service) and switching off (stop the service, take the user out of the group).
- **Context:** the release tools run in Docker containers (decisions.md 2026-11-21 — round 3, item 14). The service is inactive and the user is not in the `docker` group. The producer proposed adding the user to the group once and starting and stopping the service around each use. The PO chose to do it later, personally: guided by the producer, the PO grants access and removes it (2026-11-21).
- **Alternatives discarded:** leaving the user in the `docker` group between uses. Membership gives root-level access to the PC through Docker, so it is removed after each session. Standalone binaries of gitleaks and osv-scanner (option 2): MobSF needs Docker anyway.
- **Consequences:** the pre-audit (gitleaks over the history, osv-scanner on the dependencies) and the F-Droid lint wait for the PO's session; MobSF (RC-04, 26–27 Nov) needs one too. One session can cover all of them if it happens on 26–27 Nov.

---

### 2026-11-21 — F-Droid metadata: categories and the release APK's name

- **Status:** active
- **Decision:** Glosa's F-Droid metadata lists two categories, Development and Reading. The signed APK on each GitHub release is named `glosa-<version>.apk` (`glosa-0.2.0.apk` for v0.2.0), and the metadata's `Binaries` address points to that name. RC-08 states the name.
- **Context:** the producer drafted the metadata file for RC-10 (kept outside the repository until the key and the tag exist) and proposed Reading as the category. F-Droid's `Categories` field is a list; the PO asked for Reading and Development, asking whether only one was allowed, and agreed to the APK name (2026-11-21).
- **Alternatives discarded:** Writing, Note and Text Editor as categories: Glosa does not edit documents, and its comments are not notes. Keeping the build's name `app-release.apk`: it does not say which app or version it is.
- **Consequences:** F-Droid looks for the APK by that exact name at every version, so each release uploads it under that name.

---

### 2026-11-21 — GitHub repository: a private copy after the first secrets scan

- **Status:** active
- **Decision:** the PO's first Docker session moves forward from 26 Nov to the next time the PO is at the PC, before 25 Nov. In it, the producer runs gitleaks over the full history; with no secret found, the PO creates the GitHub repository `glosa` as private, with two-factor authentication on the account, and the producer pushes `main`. The repository stays private until 29 Nov, when the PO makes it public once RC-04, RC-05 and RC-09 pass. Release checklist order of work, new step 3; step 11 changed.
- **Context:** the commits exist only on the PC's disk, nine days before the release; the copy of the rewritten history (PD9) is on the same disk. The PO, on the producer's two proposals (1: move the session forward; 2: a one-file copy of the repository on the same disk), chose the first (2026-11-21), read as 1 only.
- **Alternatives discarded:** pushing before the secrets scan. If the scan later found something and the history were rewritten, GitHub can keep the old commits reachable by their hash, and they could be seen once the repository is public. Waiting until 29 Nov for the first push: the work would stay on one disk until then. A one-file copy on the same disk: it does not protect against a disk failure.
- **Consequences:** a second Docker session is still needed for MobSF on the release APK (25–26 Nov), and gitleaks runs again on the final history in the audit (RC-04). If the first scan finds a secret, the history is fixed with the PO before the first push.

---

### 2026-11-21 — Gap detected: older file versions in the history name other projects and the PO's phone

- **Status:** active
- **Decision:** classification (a), implement differently. The history's file contents are rewritten too, not only its messages: in every commit, the two other projects' names, a file path from one of them and the PO's phone model are replaced with the words the current files already use ("a previous project", "another project", "other project A", "a document in that project", "the PO's phone"). One commit message with the phone model gets the same change. Authors, dates, messages otherwise and the final tree stay the same. The `v0.1.0` tag moves to the rewritten commit, and the commit hashes quoted in the current files are updated. A bundle of the history before the rewrite is kept outside the repository. This is done before the first secrets scan and the first push.
- **Context:** the producer's RC-05 search with the private word list, 2026-11-21: the current files give 0 hits, but 13 of 46 commits hold the names in older file versions, and one commit message holds the phone model. The rewrite of 2026-11-19 (Brief PD9) changed messages only, while RC-05 asks for 0 hits in the history as well. A trial in a separate clone gave 0 hits on the rewritten branch and tag (one false hit: "Galaxy Store", an app store named in the research), identical authors, dates and subjects, and an identical final tree. The PO chose option 1 (2026-11-21).
- **Alternatives discarded:** publishing one commit with no history: the commit history is part of the portfolio and shows the SDD process. Publishing the history as it is: against RC-05 and the PO's rule that no file names another project.
- **Consequences:** every commit hash changes again; documents keep the updated hashes, while older file versions inside the history keep the hashes of their time. Brief PD9 and decisions.md 2026-11-19 stay as they were: messages were rewritten then, and contents now. The README says that the history was rewritten.

---

### 2026-11-21 — Gap detected: the independent security review finds ways to mislead the reviewer or stop the app

- **Status:** active
- **Decision:** the PO accepted every proposal. Classification (a), implement differently, for items 1 to 7; (b), defer, for item 8. The spec changes first, shown to the PO word for word in one message, then the code and its tests, before the release build of 25 Nov.
  1. (F1, F5) A received file name has its hidden characters, line breaks included, removed and is cut to 255 characters when the document is opened, so it cannot add fake comments to the export text or grow the stored data without limit.
  2. (F2) The indentation drawn for nested quotes and lists stops growing after a fixed depth, and a new display limit caps the length of one text, with its own message; if the emulator test confirms the freeze or crash.
  3. (F3) An address longer than 8,192 characters is not an openable link (M6), and any failure to open a confirmed link shows M7; if the emulator test confirms it.
  4. (F4) The profile-installer receiver that a library adds to the manifest is removed, so only the main screen is exported (NFR-32). The 2026-11-21 entry "Gap detected: Glosa opens a `file:` address…" assumed only the main activity was exported; the merged release manifest showed this second component, protected by the DUMP permission.
  5. (F7) An email address's local part may use only the standard characters (ASCII letters and digits, `` !#$&'*+-/=^_`{|}~ `` and dots, not first, last or doubled); otherwise the link is not openable (M6).
  6. (F6) Each export as a file goes to a new folder, and earlier export folders are deleted, so an app that kept access to an earlier export cannot read a later one.
  7. (F10) The library start-up step that asks the phone's downloadable-font service for an emoji font is removed; on older phones some newer emoji may not show. An intent whose contents cannot be read opens nothing instead of closing the app.
  8. To the backlog: a provider that never delivers the file (F8), CriticMarkup already present in a document (F9), marking the copied export as sensitive on the clipboard (F10).
- **Context:** RC-04 items (3) and (7), run early on the PO's suggestion to do the security review with an agent: an agent that saw only the repository reviewed the code and the manifest against the spec's security requirements and wrote a threat model, 2026-11-21. It reported 10 findings: 3 medium (F1 to F3; F2 and F3 not yet run), 6 low, 1 informational. No finding lets data leave the phone. The producer confirmed F1 and F4 in the code and the merged manifest.
- **Alternatives discarded:** leaving the low findings for later: each fix is small and the PO asked for everything possible for security. A limit on the number of recent documents (F5): the 255-character name cap removes the large-data case.
- **Consequences:** changes to FR-41 (Definitions), FR-42, FR-66, NFR-25, NFR-32, NFR-33 and FR-29, and possibly a new requirement for the emoji font step; HostileDocumentsTest gains the new document shapes. The audit report (RC-04) lists each finding with its fix.
- **Resolution (2026-11-22, the PO's reading of the spec changes in Glosa, `7aa5b1888102`, 2 comments):** (comment 1) message M6 is the only answer to a link longer than 8,192 characters, and its text, "Glosa only opens web and email links", would mislead for a web link that is only too long. The PO agreed to change it, but found a number of characters in the message not usable: M6 becomes one standard sentence for every link Glosa does not open, "Glosa can't open this link." / "Glosa no puede abrir este enlace.". M7 changes with it, since FR-42 now shows it also when the app that handles the link fails to start: "No app on this phone could open this link." / "Ninguna app de este teléfono ha podido abrir este enlace." Both texts shown in the chat, and the PO approved them. A separate message for long links was discarded: it needs a new requirement for a case that only hostile documents produce. (comment 2) see 2026-11-22 — Gap detected: a quoted passage can carry hidden text into the export.
- **Resolution (2026-11-22, during the code):** FR-68's instrumented verification named NFR-25's document 8, which always gives M13 and is never drawn, so it could not show the indentation cap. It now reads "a paragraph inside 30 nested quotes, and one inside 30 nested list items, is drawn as wide as inside 6" (`SecurityChangesTest`). Change shown in the chat, and the PO approved it. The code of items 1 to 7 and of 2026-11-22 — Gap detected: a quoted passage can carry hidden text into the export is in `ebb0c01`.
- **Resolution (2026-11-21, item 2, recorded 2026-11-23):** the emulator test confirmed F2 and found more. Deep quotes or lists with a long paragraph, and a code block of 500,000 short lines, closed the app, because the layout's height passed the largest size Android allows. A paragraph with twenty runs of 50,000 characters took 8.3 seconds to draw, and a table of ten cells with two such runs each took 7.7 seconds, both far above the 2.5 seconds each display limit was chosen for. So FR-68 caps the indentation at 6 levels, L3 is lowered from 50,000 to 10,000 characters, and a new limit, L5, refuses a text of more than 100,000 characters with message M13; NFR-25 gains documents 8 to 11. These changes were in the spec changes the PO read in Glosa on 2026-11-22 (the first Resolution above). The entry 2026-11-21 — Gap detected: hostile documents freeze or close the app (NFR-25) is marked partly superseded for L3.
- **Resolution (2026-11-22, baseline, recorded 2026-11-23):** after the PO approved in the chat the changes for both comments of the reading, the v0.2.0 spec is baseline 2026-11-22.

---

### 2026-11-22 — Build-tool libraries with known vulnerabilities accepted for v0.2.0 (RC-04 (2))

- **Status:** active
- **Decision:** the PO accepts the nine advisories osv-scanner reported on 2026-11-22 (O1 to O9 in `docs/verification/v0.2_security_audit.md`) for v0.2.0, with the reason below (option A). Forcing the smallest fixed versions (option B, the smallest change) goes to the backlog with priority, as the PO asked, read as the first work after the v0.2.0 release.
- **Context:** RC-04 (2) runs osv-scanner over `gradle/verification-metadata.xml`, which lists build tools as well as the app's libraries. The nine advisories are in eight libraries the Android build plugin 9.5.1 brings: Guava 33.4.0, commons-lang3 3.16.0, httpclient 4.5.6, jose4j 0.9.5, Bouncy Castle bcpkix and bcprov 1.80.2, plexus-utils 3.6.0, jdom2 2.0.6. None is in the APK: the release runtime classpath of the three modules holds none of them, and the release APK's code has no class of theirs. **Reason for accepting:** their code runs only while the APK is built, on the PC and on F-Droid's build server, never on a phone; its inputs are Glosa's own sources and dependencies whose SHA-256 Gradle checks, so an attacker able to feed it hostile input would already control the build; the critical one (O6, certificate name constraints) concerns certificate checks, and Gradle does not sign Glosa (the PO signs with apksigner, RC-01).
- **Alternatives discarded:** (B) forcing the smallest fixed version of each library into the build now (all eight are published on Maven Central): osv-scanner would report 0, but it changes a tested, reproducible build days before the release, and the plugin was tested with the old versions; deferred to the backlog with priority. (C) updating the build plugin: the latest stable version, 9.5.2, brings the same versions.
- **Consequences:** the audit report marks O1 to O9 accepted by the PO. RC-04 (2)'s rule (a dependency with a known vulnerability is updated before the release) keeps applying to the app's own libraries: an advisory in a library inside the APK is fixed, never accepted this way. osv-scanner runs again on the final dependencies before publication; any new advisory goes back to the PO. BACKLOG.md — Build-tool libraries: smallest fixed versions.
- **Resolution (2026-11-30):** option B done on `main`. The smallest fixed versions are set as constraints on the build classpath and on lint's classpath, and the dependency checksums are regenerated. A check of the OSV database over the new checksums finds 0 advisories, and the unsigned release APK is byte-identical to v0.2.0's.

---

### 2026-11-22 — Security policy: advisories, credit, no bug bounty

- **Status:** active
- **Decision:** `SECURITY.md` commits to three things the PO approved: once a confirmed problem is fixed in a release, its report is published as a GitHub security advisory; the reporter is credited in it unless they ask not to be; there is no bug bounty. Reports arrive only through GitHub's private vulnerability reporting, with no response time (Brief R11), and only the latest release gets fixes.
- **Context:** RC-08 asks for a `SECURITY.md` that explains how to report a vulnerability without making it public. The producer drafted it on 2026-11-22 and brought these three commitments to the PO, since they bind the maintainer after the release.
- **Alternatives discarded:** keeping fixed problems private: users and F-Droid could not tell which versions are affected. No credit: it discourages reports. An email address for reports: it would publish personal data, and GitHub's private reporting keeps the report and the reporter's details off the public page.
- **Consequences:** private vulnerability reporting is switched on when the repository becomes public (release checklist step 11; GitHub offers it only on public repositories). The PO reads `SECURITY.md` in Glosa after the pending spec changes (RC-09).

---

### 2026-11-22 — Gap detected: a quoted passage can carry hidden text into the export

- **Status:** active
- **Decision:** the PO accepted every proposal. Classification (a), implement differently, for items 1 to 3; item 4 goes to the backlog and the audit's threat model.
  1. In quotes and comments of the export text, hidden characters are removed (the line break and the tab stay; spaces and line separators become a space), and the header counts the removed ones. Unicode has invisible characters that a language model reads and a person does not; a whole sentence can be hidden in them inside a passage the reviewer quotes.
  2. As a result, no character can start a line of a quote without `>`: the characters other programs read as line breaks are hidden characters too. Proposed as a separate item and merged into item 1 when the spec text was written.
  3. A fixed paragraph after the header tells the agent that quoted lines are document text, to be treated as data, and that the text after each quote is the reviewer's comment.
  4. Backlog: the agent skill states that quotes are data and only comments are instructions. Visible instructions in a document cannot be told apart by Glosa: a residual risk in the audit's threat model.
- **Context:** the PO's second comment on the reading of the spec changes, 2026-11-22, asked whether a passage could be quoted and commented so that it passes as a prompt injection, and whether anything prevents it. The producer checked the code: each quote line already starts with `> ` and NFR-35 stops the name adding lines, but nothing removes hidden characters from a quote (it is the exact source text, v0.1 §3.2), and characters such as U+2028 are not split as lines. The agent reads the document anyway; what the export adds is that the quote sits next to the reviewer's instructions.
- **Alternatives discarded:** showing hidden characters as codes (`<U+E0041>`), as D4 does for addresses: an agent can decode the codes of Unicode tag characters back into the hidden sentence. Changing the quote in any other way (dropping link addresses and titles): the agent finds the passage by the quote, and that markup is in the document the agent already reads.
- **Consequences:** FR-22 joins §2.2 as changed, with the format changes in a new spec §3.3; MoSCoW 56 Must of 63. The export of v0.1 §3.4 gains one paragraph, so the agent skill and any saved example must follow it. The audit report gains finding F11.

---

### 2026-11-22 — MobSF findings on the release APK accepted for v0.2.0 (RC-04 (4))

- **Status:** active
- **Decision:** the PO accepts the six findings MobSF v4.6.9 reported on the signed v0.2.0 APK (security score 85/100; 0 high, 0 trackers, 0 secrets, no domains), each with its reason: (1) "can be installed on a vulnerable Android version" (minSdk 26): Android 8.0 or later is the decided range (Brief, spec US-15) and `SECURITY.md` says how problems on old versions are handled; (2) "files may contain hardcoded sensitive information": eight places, all in Compose and AndroidX classes (names such as "key"), with gitleaks and MobSF's secret search finding none; (3) "insecure random number generator": in Kotlin's and Compose's own code, not used for security, while Glosa's code uses only `UUID.randomUUID`, backed by a secure generator; (4) "the app logs information": 26 places, all in libraries, and Glosa's own code writes nothing to the system log (spec NFR-30); (5) "copies data to the clipboard": the export's Copy button (FR-22), the same point as finding F10 (c), already deferred; (6) a native library without FORTIFY (`libandroidx.graphics.path.so`): Google's Compose library, which Glosa cannot rebuild. The PO accepted them, on the producer's question with yes as the default.
- **Context:** RC-04 (4) runs static analysis on the release APK. MobSF ran in a container with no network on 2026-11-22, on the APK the PO signed that day (SHA-256 `a2c43733d800…`). The findings were mapped to their original classes through R8's mapping file.
- **Alternatives discarded:** removing the libraries' log calls or random generators with R8 rules: they are not Glosa's behaviour, and changing library code days before the release adds risk without a security gain.
- **Consequences:** the audit report lists them as M1 to M6, accepted by the PO; renamed MobSF-1 to MobSF-6 on 2026-11-23, so as not to mix them with the app's messages. A new release APK means a new MobSF run (release checklist, the rule on the published APK).

---

### 2026-11-22 — Working files kept private

- **Status:** active
- **Decision:** seven files are not published. They stay on the PC as private working files and leave the repository: `BACKLOG.md`, `STATUS.md`, `docs/inputs/2026-11-17_po_request.md`, `docs/verification/document_reviews.md` (the review log), `docs/verification/sc2_tally.md` and the two agent definitions in `.claude/agents/`. The producer keeps using them as `CLAUDE.md` describes, and RC-09's check before each push still reads the review log. They are also removed from the history, in one rewrite on 2026-11-28, before the push of release step 11. Public documents that point to one of these files say it is private, except this log, where this entry explains them; mentions of a backlog entry by name ("backlog: …") stay. Two of the files back results the README states, so their content goes into the v0.2.0 verification report in summary: the SC2 tally's rows without document names (SC2, SC5, Brief A1), and RC-09's totals (documents reviewed, comments, each review with its fingerprint).
- **Context:** RC-09's second batch of public documents. When `BACKLOG.md` was sent for reading, the PO decided not to publish it, asked for the list of other files that could stay out, and chose five more. The PO's reason, confirmed on 2026-11-22: they are day-to-day working files that serve the producer, not a reader, and the results they back are given in summary in the verification report. The producer's analysis of the impact on the portfolio: the loss is mostly evidence, not content. The largest is the evidence for SC2 and for the PO's review of every document, both kept by the summaries in the verification report. The initial request, the agent definitions and `STATUS.md` cost less; the README describes the first two in a sentence each. The PO confirmed after the analysis.
- **Alternatives discarded:** publishing `BACKLOG.md` with the PO's quotes removed; removing the files from the current version only, which leaves their old versions visible in the public history; removing every mention of the backlog, which changes the Brief and both specs more.
- **Consequences:** the files are out of the index and listed in the local exclude file, so they cannot be committed by mistake. Four entries of 2026-11-19 are marked as partly superseded by this one (PO review of public documents; Revision of The PO reviews every v0.2.0 document; Publication readiness: README, measured problem, atomic requirements, verified sources, history (PD9), point 2; Brief A1 measured from the SC2 tally). Changes shown to the PO in the chat: README (documentation table, My role, How it was built, and the history line at the gate), release checklist (status line, RC-07, RC-09), Brief (A1, SC2, scope), glossary (Review log), v0.1 verification (SC1), v0.1 spec (Won't table) and the `CLAUDE.md` project section. The third history rewrite changes every commit hash: hashes quoted in documents are updated in the same step, and the private repository on GitHub gets the new history at release step 11.

---

### 2026-11-22 — Privacy word list: the name of the session-link line leaves the history

- **Status:** active
- **Decision:** the name of the session-link line, one entry of the private word list (RC-05), is removed from the files and from the history instead of being accepted as a false hit. In this log, the four sentences that named it now say "the session-link line"; the older versions of files that name it are rewritten in the history rewrite of 2026-11-28 (decisions.md 2026-11-22 — Working files kept private). RC-05's search must then give 0 hits, with no exception.
- **Context:** the privacy pass found the entry in four sentences of this log and in 27 objects of the history. Every hit named the line removed from the commit messages on 2026-11-19; no session link is in any file or commit. The producer offered three options: accept them as false hits, explained; change the list entry to the link's form; or remove the name in the rewrite already planned for 2026-11-28. The PO chose the third.
- **Alternatives discarded:** accepting the hits as false, explained in RC-05's record: a check that passes with exceptions is weaker. Changing the list entry to the link's form: the name alone would no longer be caught.
- **Consequences:** the four changed sentences are shown to the PO in the chat. The rewrite of 2026-11-28 also replaces the name in older file versions; afterwards the word-list search runs on every file and the whole history.

---

### 2026-11-22 — Public records state the PO's decisions as facts

- **Status:** active
- **Decision:** public files no longer quote the PO. What the PO decided, asked or answered is stated as a fact in English ("the PO agreed", "the PO chose option B", "the PO asked for…"). Applied on 2026-11-22 to the methodology notes, the `CLAUDE.md` project section and this log, about 120 quotes, each replaced by what it said. Private working files (decisions.md 2026-11-22 — Working files kept private) may still quote. Point 9 of 2026-11-21 — spec-reviewer report, round 3, which kept the quotes as evidence of the method, is superseded in that part, and RC-05 says so.
- **Context:** in the RC-09 readings of 2026-11-22 the PO asked to remove a quote from the methodology notes, then to apply the same criterion to the other quotes there, to the `CLAUDE.md` project section and to this log. The PO's reason, confirmed on 2026-11-22: what matters is each decision and its reasons, not the wording of chat messages, and the record reads more professionally without them.
- **Alternatives discarded:** keeping the quotes as evidence, as RC-05 allowed: the decisions keep their evidence as facts, with dates, and Spanish quotes in an English record read worse for most readers.
- **Consequences:** new entries state the PO's answers as facts. Where an answer had to be interpreted, the entry still says how it was read. RC-05's sentence on the PO's words changes, shown to the PO in the chat.

---

### 2026-11-23 — Final review of the public documents before publication

- **Status:** active
- **Decision:** the PO accepted every proposal from a last review of the documents to be published. The producer applies the editorial findings (references, superseded marks, missing records, glossary terms and wording, about 30) and sends them to the PO as one changes-only copy to read in Glosa. Nine changes were the PO's to decide:
  1. README "My role": product owner and functional analyst; the PO took or approved every decision, most of them started as the producer's proposal, and this log says which; five linked moments where the PO changed course.
  2. This log opens with an index: date, linked title, type and origin (the PO's request, the producer's proposal, a proposal the PO changed, or something found by a test, a review or a check), with the entries to read first marked.
  3. README: a legend for the documents' vocabulary (PO, producer, `md_editor`, ID prefixes), a tech stack line, a revised 10-minute reading path, and "Three decisions" with links.
  4. The SDD template: the README says it is the PO's own template, reproduced in `CLAUDE.md`, with its own repository not public (option a). This refines point 5 of 2026-11-19 — Publication readiness: PO answers on notes, FR-11, commit trailers, history rewrite, template.
  5. The Brief and the v0.2.0 spec move their baseline history and scope references from the header to a "Document history" section at the end; the v0.2.0 spec's MoSCoW defence becomes a short table.
  6. The release checklist opens its items with a short table (ID, item, pass criterion, status); the full text of each item follows, folded.
  7. The methodology notes get a provisional v0.2.0 retro before publication, and their title becomes Glosa.
  8. Detail a reader does not need leaves this log: a sentence about a USB stick, two times given to the second, and a clause on when the PO read.
  9. The README results give the provisional figures for SC2 and SC5 and link each result to its evidence; the figures are updated at the gate.
- **Context:** the PO asked for a last analysis of every document to be published, for consistency and for portfolio quality, with agents if needed. On 2026-11-22 two independent general-purpose agents read the repository at `c587110` without the conversation: one checked consistency across documents, the other read the repository as a hiring manager would. The consistency check found two blockers. Brief PD9 said the history was published with its content unchanged, which stopped being true with the rewrite of 2026-11-21, and the v0.2.0 spec cited step 8 of the release checklist instead of step 9. It also found about 30 smaller points, among them two quotes of the PO left in the Brief and the alternatives research, three decisions with no record in this log (L3 lowered to 10,000, and the baselines of 2026-11-22 of the spec and the checklist), and the provider named in the alternatives research. The portfolio reading found the work strong enough for an interview; its main points were a more precise "My role", a way into this log, and a legend for the vocabulary. The producer sent the editorial findings as one batch and the nine changes with yes as the default; the PO accepted all of them, with option a for point 4 (2026-11-23).
- **Alternatives discarded:** for point 4, publishing only the project section of `CLAUDE.md` and keeping the template private: the producer reads the template from that file, and a split adds a file to keep in step. Sorting the glossary and changing the README's main screenshot, both proposed by the portfolio reading: little gain for the work.
- **Consequences:** every change is shown to the PO before the commit and logged in the review log (RC-09). The missing records are added to their entries as dated resolutions, and entries that later decisions changed get a partly superseded mark; apart from point 8, no entry is rewritten. Brief PD9 and the entry of 2026-11-19 now point to the later rewrites, although 2026-11-21 — Gap detected: older file versions in the history name other projects and the PO's phone had left them unchanged: read next to the README, they contradicted it. Point 9's figures change at the gate with the verification report (release checklist step 10).

---

### 2026-11-28 — Gap detected: selection handles are misplaced after scrolling and cut off at the screen's edges

- **Status:** active
- **Decision:** classification (a), implement differently. Two changes go into v0.2.0, both Must: the selection handles are drawn at the ends of the selection also after the document has been scrolled (new FR-70), and the document's text gets side margins of 28 dp instead of 16 dp, so that a handle at the start or the end of a line is drawn whole (new FR-69). The release APK is built again, and every check on it runs again (release checklist, the rule on the published APK).
- **Context:** on 2026-11-23 the PO found in use that the selection handles looked displaced and were hard to place near the edge of the screen. In the PO's screenshots both handles were about 16 dp to the right of the selection, and the right one was partly off the screen. The PO chose to fix it before the release. At first the producer reproduced only the second part, on the Android 16 emulator: each handle is 23 to 25 dp wide, so with a 16 dp margin a handle at a line's edge was partly off the screen. Two test builds on the PO's phone, with a 28 dp margin set in two different ways, drew the handles in place, but in a short document that needed no scrolling. On 2026-11-28 the producer reproduced the shift on the emulator after scrolling a long document with quotes and lists. While scrolling, the list reuses the views of a block that leaves the screen for a block that enters it; when the two have different indentation, such as a quote's 16 dp and a plain paragraph's none, the handles keep the old indentation, to the right or to the left. A third test build, which reuses views only between blocks of the same kind and indentation and has the 28 dp margin, drew the handles in place after scrolling, on the emulator and on the PO's phone. The PO chose both changes, the producer's recommendation. Selecting text precisely is the app's main action.
- **Alternatives discarded:** only the reuse fix, with the 16 dp margin: a handle at a line's edge stays 7 to 9 dp off the screen. No view reuse in the document at all: it also works, but every block that enters the screen is built from scratch. Handles that turn inward near the edge: Compose's text field does not do it, and drawing the app's own handles is days of work. Publishing v0.2.0 as it is and fixing it in v0.2.1: selecting text is the first thing a new user tries.
- **Consequences:** FR-69 and FR-70 in the v0.2.0 spec, which reaches a new baseline; MoSCoW 58 Must of 65 (89.2 %); the Document view and the CHANGELOG say so. The document's text is 24 dp narrower, 7 % on a screen 360 dp wide. A new release build: two clean builds compared, F-Droid's build and scanner again, the PO signs it, MobSF runs again in a Docker session the PO switches on, and the PO installs it over the current one (same key, comments kept). The store screenshots are made again with the new margins, and the audit report and the verification report give the new APK's SHA-256.

---

### 2026-11-28 — Two defects found in the release verification are fixed before publication

- **Status:** active
- **Decision:** both defects are fixed in v0.2.0, and the release APK is built again. (1) A document opened from another app while Settings, About or a licence was open appeared behind that page; now the pages close and the document shows at once (v0.1 FR-01). (2) At large font sizes, the button's round shape cut the comment count on the top bar; now the count sits outside the button, in the same place, and grows with the text (NFR-26). No requirement changes: both are defects against requirements that were right.
- **Context:** the producer found both on 2026-11-28, in the demonstration pass on the Android 16 emulator with the signed release APK. The first has a new instrumented test, which fails without the fix. The second was checked with screenshots at 100 %, 130 % and 200 % font size; at 100 % the top bar is the same pixel for pixel, so the store screenshots stay valid.
- **Alternatives discarded:** publishing v0.2.0 as it is, with both as known issues fixed in v0.2.1: the new build fits before the release date, and a document that seems not to open is a bad first impression.
- **Consequences:** a new release build, with every check on the published APK again: two clean builds compared, F-Droid's build and scanner, the PO signs it, MobSF in a Docker session the PO switches on, and the PO installs it. The verification report lists both defects and their fixes.

---

### 2026-11-28 — NFR-09: what each view gives to TalkBack is inspected on the emulator

- **Status:** active
- **Decision:** NFR-09's demonstration, a TalkBack walkthrough of every view, becomes an inspection: the label, type and state that each view gives to TalkBack, in English and Spanish, on the Android 16 emulator. The instrumented test that every control has a label stays. The verification report says that TalkBack itself was not run, so how the labels sound and TalkBack's gestures are not checked.
- **Context:** the emulators have no TalkBack, and installing it from a third-party download site is not safe. On the PO's phone the walkthrough means learning TalkBack's gestures, which the PO chose not to do two days before the release. What TalkBack reads aloud comes from the label, type and state that Android gives it for each element, and the emulator shows them.
- **Alternatives discarded:** a short walkthrough on the phone, with three checks; leaving the demonstration for v0.2.1, which would publish a Must without verifying it; building TalkBack from its source for the emulator: hours of work for one check.
- **Consequences:** NFR-09's verification method changes in the v0.2.0 spec, which reaches a new baseline; the MoSCoW count does not change.

---

### 2026-11-28 — Gap detected: two TalkBack labels differ from the spec

- **Status:** active
- **Decision:** (1) The back icon's Spanish label was "Volver"; the spec says "Atrás", which is also the word Android uses. The app is changed to match: a defect, with no change to the spec. (2) The comments icon's label gives the count, "3 comments" / "3 comentarios", because TalkBack does not read the badge; the spec listed only "Comments / Comentarios". Classification (a): the spec is corrected and the app stays as it is.
- **Context:** found on 2026-11-28 in the NFR-09 inspection on the Android 16 emulator (decisions.md 2026-11-28 — NFR-09: what each view gives to TalkBack is inspected on the emulator). Every other label matches the spec in both languages.
- **Alternatives discarded:** changing the spec to "Volver": Android says "Atrás" for going back. A comments label without the count: a TalkBack user would have to open the list to know how many comments there are.
- **Consequences:** the labels in §5 of the v0.2.0 spec change, and the spec reaches a new baseline. The release APK is built again before the PO signs it, with two clean builds compared. The verification report gives the inspection's result.

---

### 2026-11-29 — The private repository on GitHub is created again before the rewritten history is pushed

- **Status:** active
- **Decision:** before the push of release step 11, the PO deletes the private repository on GitHub and creates it again, empty, with the same name. The rewritten history (decisions.md 2026-11-22 — Working files kept private) is pushed to the new repository, which becomes public as planned.
- **Context:** on 2026-11-22 the history was pushed to the private repository while the private working files were still in it. After a force-push, GitHub keeps the old commits and can still show one to anyone who has its hash, until GitHub's support removes them; older file versions in the public history quote some of those hashes. The producer offered two options and recommended this one; the PO chose it.
- **Alternatives discarded:** a force-push, then asking GitHub's support to remove the old commits: they would stay visible until support acts, and when that happens is outside the project's control.
- **Consequences:** the repository's address does not change, and nothing on GitHub is lost: the repository held only `main` and the tag `v0.1.0`, with no issues, releases, stars, forks, description or topics. The description, the topics and the settings of RC-04 (6) are set at step 11, as planned. Deleting and creating the repository need the PO's credentials, so the PO runs both commands. Release checklist step 11 says so.

---

### 2026-11-29 — Gap detected: GitHub does not notify the PO of an issue the PO opens

- **Status:** active
- **Decision:** classification (a), implement differently. RC-08's check changes: before the repository becomes public, the PO opens a test issue from the app's Report a problem (spec FR-55) and closes it, and the repository is watched with all activity, so that issues opened by others reach the PO as notifications. The verification report says that the notification for another person's issue was not tested.
- **Context:** RC-08 asked for a test issue to reach the PO as a notification before the repository becomes public. GitHub sends no notification for a person's own activity, so with the PO's only account the test cannot show one. The producer found it on 2026-11-29, before the test, and offered two options; the PO chose this one, the producer's recommendation.
- **Alternatives discarded:** a test issue opened from a second GitHub account: an extra account for one check.
- **Consequences:** RC-08's verification method in the release checklist changes. The test also checks, on the PO's phone, the app's way to the issues page.

---

### 2026-11-29 — Gap detected: F-Droid asks for 3 months of active development before inclusion

- **Status:** active
- **Decision:** classification (b), defer. The F-Droid inclusion request (RC-10) is submitted on or after 2027-02-18, three months after the first commit, with the latest version at that time. Meanwhile the work moves on to the next version. SC6 is not met, and the README and the verification report say so; its wording does not change.
- **Context:** F-Droid's inclusion policy asks that an app has been actively developed for at least 3 months, unless it has proven users, its author maintains other apps on F-Droid, or it is made only for an event (Quality Control, point 6), and the merge request template of `fdroiddata` asks submitters to check that point. Glosa's first commit is from 2026-11-18, and none of the exceptions applies. The technical research of 2026-11-18 summarised the policy without this point. The producer found it on 2026-11-29 while preparing the request's text, after the PO had created a GitLab account, a fork of `fdroiddata` and a branch with the metadata file. The producer offered two options and, when the PO asked, recommended waiting; the PO chose it.
- **Alternatives discarded:** submitting on 2026-11-30 with a note on the date: F-Droid would not include Glosa before 2027-02-18 anyway, so the request would only meet SC6, and it would go against a point the template asks submitters to check.
- **Consequences:** RC-10 and steps 12 and 13 of the release checklist change. Until F-Droid includes Glosa, the GitHub release is the way to install it. The PO's fork and its branch stay; before the request, the metadata file gets the latest version, and SC7's checks (RC-02, RC-03) run again on it. GitLab asks the PO to verify the account with a phone number or a card before it runs the fork's pipeline. As the template advises, that is not done: the request says so, and F-Droid runs the pipeline.
- **Note (2026-11-30):** the policy does not say where the 3 months start. The commits start on 2026-11-18, while GitHub shows the repository as created on 2026-11-28, when it was created again for the history rewrite (decisions.md 2026-11-29 — The private repository on GitHub is created again before the rewritten history is pushed). The date stays 2027-02-18, and the request says in one sentence why the repository is newer than its commits (planning research for v0.3).

---

### 2026-11-29 — v0.2.0 postmortem: process changes for v0.3

- **Status:** active
- **Decision:** fourteen process changes, from v0.3 on. The rules in full are in `CLAUDE.md` (Process from v0.3); here, one line each.
  - (C1) Decision records by weight: full for product, scope and architecture; short for process and release; none for minor changes (refined by C10).
  - (C2) The PO's product copy shows only what changes; the deterministic spec stays one complete document, updated in place, with a list of changes per version.
  - (C3) Every step that depends on another platform is read in full and tried at planning time.
  - (C4) Every inspection and device test runs before the release build; after it, only the checks on the APK.
  - (C5) A local git hook runs the private word-list check on every commit and the review-log check before every push.
  - (C6) One baseline per version, after the independent reviewer; later fixes are collected and reviewed together.
  - (C7) Requirements stay atomic, grouped by feature, with a two-line summary at the head of each group.
  - (C8) Two layers of documents: a short product copy for the PO, kept privately until the version is published and then deleted; the deterministic spec, checklist and verification for the agents, reviewed by agents and the producer. The PO does not review technical documents by default; a technical change that alters what the user sees or can do goes back to the PO.
  - (C9) Three freeze points (design, spec, code); after code freeze only blocking defects are fixed; a release candidate signed with a test key is used on the PO's phone; the release key signs once.
  - (C10) A document is written only when someone will need it later; the rest stays in the chat. Minor changes have no decision entry. The PO approves in the chat, comments passages in Glosa and decides through numbered questions.
  - (C11) Specialised agents, each once per version at its point: platform researcher, spec reviewer, security reviewer, accessibility and UX reviewer, privacy reviewer. Mechanical checks are scripts. The producer orchestrates the agents and triages their findings.
  - (C12) Also a UI designer in the design phase, a coherence reviewer at each freeze, an architect, and two developers (UI and core) as a pilot in v0.3. The producer splits the work into tasks.
  - (C13) A private `TRACKER.md` holds epics, stories, tasks, bugs and ideas, with owner, status and times. It replaces `BACKLOG.md`, and `STATUS.md` keeps only the session's state.
  - (C14) The v0.3 retro measures the changes against v0.2: spec baselines (target 1; v0.2: 8), APK signatures (1; 3), history rewrites (0; 3), surprises from external platforms on the day (0; 3), defects found after code freeze, the PO's reading time in every review, and the agents' figures from the tracker. What does not improve is changed or removed.
- **Context:** the producer's postmortem of v0.2.0, read by the PO in Glosa with 21 comments, found five problems: documents heavy for the size of the app (about 82,000 public words for about 2,000 lines of Kotlin), surprises from external platforms on the day, a release APK signed three times, a history rewritten three times, and 19 reviews and 8 baselines of the v0.2 spec. Most of the PO's time went to technical documents and to new versions of documents already read, and less to product design. The producer proposed C1 to C7, each with a recommended default, and the PO accepted them. The rest came from a dialogue on the PO's comments. The PO asked for documents of two kinds, product ones for the PO and deterministic ones for the agents, with the product copies kept out of the repository (C8). The PO asked for more agents: a UI agent, a coherence reviewer, a task splitter, and front-end and back-end agents (C12); the producer kept the splitting as planning, mapped front and back onto the app's UI and core, since Glosa has no server, and proposed the developers as a pilot. The PO asked for one place, in the project's Markdown and with nothing to install, for the project's work (C13). C2 was first a spec of changes only; after C8 its readers are the agents, who work better from one complete document, so the producer proposed the change and the PO accepted it. C7 settles the backlog item on the rule "one requirement, one behaviour".
- **Alternatives discarded:** keeping the v0.2 process. For C2, a spec of changes only. For C7, the rule as it was, or one requirement per feature with numbered rules inside. For C12, a separate agent to split tasks. For C13, Backlog.md, Task Master or GitHub Issues, which need something installed, cost money or make every task public.
- **Consequences:** `CLAUDE.md` takes the rules in full, since the PO asked that every change of method be written there; `docs/methodology_notes.md` gets the v0.2.0 retro; `BACKLOG.md` moves to `TRACKER.md`. The release checklist, the review log and RC-09's script are adapted when v0.3's work reaches them (the two kinds of review of C8).

---

### 2026-11-30 — Decision entries: closed by the PO, reviewed by the producer

- **Status:** active
- **Decision:** a decision is closed only when the PO says so; an ok to a list of proposals starts the discussion of their content. Once a decision is closed, the producer writes its entry and reviews it against the chat, as a producer review (C8). The PO approves an entry word for word only when it quotes the PO or touches something sensitive to publish, and can read any entry at any time.
- **Context:** on 2026-11-30 the producer took the PO's ok to a list of candidates for v0.3 as the close of its scope and wrote the entry, while the PO expected to discuss the content first. Approving the text of every entry also adds reading to decisions already taken in the chat, which the v0.2.0 postmortem set out to reduce. The producer proposed the rule, and the PO accepted it.
- **Consequences:** `CLAUDE.md` (Process from v0.3, Records by weight) takes the rule, and the review log records these entries as producer reviews. The scope of v0.3 stays open until the PO closes it.

---

### 2026-11-30 — Repository security for v0.3: dependency submission, immutable releases, OpenSSF Scorecard

- **Status:** active
- **Decision:** three changes, from the planning research of v0.3.
  - (1) GitHub's automatic dependency submission is switched on, so that Dependabot alerts cover the Gradle dependencies between releases. The scan of the dependency checksums before each release stays.
  - (2) Release immutability is switched on before v0.3 is published: once a release is published, its files and its tag cannot be changed or deleted, and GitHub adds a signed attestation of the release.
  - (3) OpenSSF Scorecard joins the release work of v0.3. Its official workflow is added at planning time, with read-only permissions. The goal is that every check that applies to a project with one maintainer passes, and that the release checklist says why each other check does not apply.
- **Why:** the research found that Dependabot listed 0 dependencies, since GitHub cannot read Gradle build files without submission. Without immutability, anyone with write access to the repository, including someone who took over the account, could replace a published APK, and a first-time downloader would not notice. The PO asked for the highest security standards; Scorecard measures the repository against a public standard instead of only its own checklist. The producer proposed each change, and the PO accepted them.
- **Consequences:** a mistake in a published release is fixed with a new version, never by replacing a file; the release is drafted, its files attached and their SHA-256 compared with GitHub's digest before it is published. The release checklist gets these steps, the Scorecard item, and Dependabot's real coverage in RC-04 (6). Some Scorecard checks cannot pass for one maintainer (reviews between people, 90 days of activity, contributors from several organisations), so the score is not the goal. The first submission run failed on a defect of the dependency checksums, which was fixed the same day.

---

### 2026-11-30 — v0.3 scope: comment better; several rounds move to v0.4

- **Status:** active
- **Decision:** v0.3 makes commenting work as the reviewer expects. Its scope:
  - (1) a new reading surface: the reviewer selects text by dragging, as in other apps, across paragraphs, table cells and code blocks, and comments on the selection from the selection menu. A handle dragged to the edge of the screen scrolls the document, if the build shows it can be done; if not, the producer brings it back to the PO.
  - (2) each document reopens where the reviewer left it;
  - (3) a "Language" row in Settings opens Android's own language setting for the app (Android 13 and later); on earlier versions the row is hidden and the app follows the phone;
  - (4) the ⋮ button of each row in the document list gets a TalkBack label that names the document;
  - (5) the three findings left open by the security review of 2026-11-21 (two low, one informational) are fixed: a file that is never delivered leaves the app loading (F8), CriticMarkup already in the document looks like comments in the annotated copy (F9), and the export goes to the clipboard without being marked sensitive (F10) (decisions.md 2026-11-21 — Gap detected: the independent security review finds ways to mislead the reviewer or stop the app);
  - (6) Compose 1.13, which needs compileSdk 37.1, and the Android build plugin 9.5.3. Kotlin stays on 2.4, unless CodeQL supports 2.5 before spec freeze and 2.5 brings something Glosa needs.

  v0.4 is planned, not closed: several review rounds. A document is recognised as a new version of one the reviewer already has, by its file name with a confirmation question, or through an explicit "Open new version" action. Its comments move to the same passages in the new version (re-anchoring); a comment whose passage is gone is kept as an orphan comment; a comment can be marked as resolved; and the passages changed since the commented version can be marked, with a switch in Settings. A table of contents is a candidate.
- **Context:** comments belong to one version of a document (v0.1 FR-04), so after the agent revises a document a second round starts empty. In the PO's real use, documents arrive through "Open with", are read in full, and pile up in the list. The PO also asked to comment on passages that span paragraphs, which v0.1 left out because each block is its own selectable field (decisions.md 2026-11-18 — Gap detected: a selection cannot span blocks). The producer first proposed marking a start and an end in two selections, which works on the current surface; the PO rejected it as counter-intuitive and asked for selection as in other apps. A prototype on 2026-11-30 (a local branch with Compose 1.13, on an Android 16 emulator) showed that one selection container over the whole document gives drag selection across blocks, the comment item in the selection menu, and exact source positions, read from position annotations that the selected texts keep, repeated words included. The selection survives scrolling, and markers added no measurable time on the 40 KB fixture. A handle at the screen's edge does not scroll the document by itself, and TalkBack was not tested. The new surface replaces the one that re-anchoring and highlights rest on, and drops the text-field API that Compose 1.13 deprecates. Carrying it and the several-rounds features in one version would carry two large risks at once, so the producer proposed splitting by theme; the PO accepted the split and closed v0.3's scope.
- **Alternatives discarded:** marking a start and an end (counter-intuitive for the PO). Everything in v0.3 (two large risks in one version). A choice of language inside Glosa on every Android version (more work and tests, above all on Android 8). A Settings switch for the reading position (every reader app reopens where you left; another row and its texts for little gain). A comment type and a notice of comments not exported yet (little value: the agent reads the intent from the text, and the conversation asks for the feedback). Highlight colours, search, larger tables, reporting by email, a comments file next to the `.md`, the MRSF export, the agent's replies and fuzzing stay in the backlog.
- **Consequences:** the spec is updated in place with a list of changes for v0.3: FR-25 (a selection stays within one block) and the Won't line "comments across several blocks" change. The UI designer drafts the screens of the product copy, which the PO reads in Glosa and approves at design freeze (C9). At spec freeze the architect splits the work into core and UI tasks for the two developers' pilot (C12). TalkBack selection and hostile documents are checked early in the build, and the accessibility reviewer looks at them again at code freeze. The Brief's scope gets the v0.3 and v0.4 lines. The release work of v0.3 follows decisions.md 2026-11-30 — Repository security for v0.3.

---

### 2026-12-01 — v0.3 design freeze: the PO's answers on the product design

- **Status:** active
- **Decision:** the PO approved v0.3's product design on 2026-12-01; nothing new enters v0.3 after it (design freeze, decisions.md 2026-11-29 — v0.2.0 postmortem: process changes for v0.3, C9). The design answers eight questions:
  - (1) **Selection bar:** while text is selected, a bar at the bottom shows the selected lines and a Comment button, and says before anything is written when the selection is too long to comment.
  - (2) **Select all** stays in the selection menu if the build shows that it selects the whole document, not only the part drawn on the screen; otherwise it is removed and the PO is told.
  - (3) **Commenting with TalkBack:** each paragraph, heading, table cell and code block offers "Comment on this …", with the whole block as the passage, and "Show comments", and tells TalkBack when it has comments. TalkBack's own text selection is kept if it works, with no promise.
  - (4) **A tap while text is selected** only clears the selection, as in other apps. Nothing of v0.2.0 is lost: with nothing selected, a tap on a link or on a commented passage acts as before.
  - (5) **A file that never arrives:** a Cancel button on the loading screen, a waiting text after 10 seconds, and an automatic stop once nothing has arrived for 30 seconds, counted from the last data received.
  - (6) **The Language row** goes last in Settings, so the rest of Settings is the same on every Android version.
  - (7) **The annotated copy's last line** counts the CriticMarkup marks from the document that were escaped, only when there are any.
  - (8) **The export copied as sensitive** is accepted even if a keyboard leaves it out of its paste suggestions, since a long press and Paste still work; it is checked with the PO's keyboard during the build.

  Product copies also stop asking the PO to comment in Glosa specifically (CLAUDE.md, commit 42d0568).
- **Context:** the UI designer drew v0.3's screens and the producer wrote the stories into a product copy, which the PO read and commented on. Three answers came out of the discussion of those comments. The PO leaned towards keeping Select all; the producer pointed out that the whole document is almost always too long to comment and that a lazily drawn document may select only part of itself, so it stays on that condition. The PO asked what would happen to the v0.2.0 taps; with nothing selected they are unchanged. The PO judged an automatic stop more robust than Cancel alone; a fixed 30-second stop would cut off a slow file that keeps arriving from a cloud app, so the 30 seconds count from the last data received. A cloud app that downloads the whole file before handing it over still gets 30 seconds from the start, enough for 1 MiB at about 35 KB per second.
- **Alternatives discarded:** no bar, with Comment only in the selection menu and the length shown only after tapping it; a bar shown only when the selection is too long. Select all removed outright, or replaced by "Select paragraph" (more work; kept for later). No way to comment with TalkBack in v0.3. A tap that also opens a link or the comments while text is selected, as in v0.2.0. Cancel with no automatic stop; a fixed 30-second stop. The Language row first. No count in the copy, or a sentence that is always there. The export left unmarked on the clipboard.
- **Consequences:** `docs/spec.md` follows these answers: the selection bar (FR-84, FR-85, FR-90), Select all and its condition (FR-86), the TalkBack block actions (FR-91 to FR-93), the tap and Back while text is selected (FR-87, FR-88), opening a file (FR-71 to FR-76), the Language row (FR-97 to FR-101), the escaped marks (FR-94, FR-95) and the sensitive mark (FR-96). The product copy stays private and is deleted once v0.3 is published, so this entry is the public record of the answers.

---

### 2026-12-01 — v0.3 spec freeze: the PO's answers on the reviews; Select all removed

- **Status:** active
- **Decision:** after the spec-reviewer, the coherence-reviewer and the architect read the v0.3 spec, the PO closed seven points, each on the producer's recommended answer:
  - (1) **Scrolling at the edge:** the document scrolls while the reviewer drags a selection handle near the top or the bottom of the document area, as Android does; in a wide table or code block the handle may also scroll it sideways. A finger held still does not scroll.
  - (2) **No Comment in the selection menu while the selection is too long**; the selection bar says so.
  - (3) **Opening the comment editor clears the selection**, and it stays cleared if the reviewer cancels, as in v0.2.0.
  - (4) **A second document opened while one is loading replaces it**; the first one's content is discarded.
  - (5) **A block's TalkBack action "Show comments" opens the list titled after the block** ("Comments on this paragraph (N)", heading, cell or code block), because a block can hold several passages.
  - (6) **Texts the product design did not show are approved:** message M15 when Android cannot open its language screen, the Spanish TalkBack labels, and the loading screen with Cancel, which also shows briefly when a document opens from the list.
  - (7) **No target date for v0.3** until the feasibility task of the new reading surface reports; the producer then proposes one.

  Select all is removed from the selection menu by the rule agreed at design freeze (decisions.md 2026-12-01 — v0.3 design freeze: the PO's answers on the product design, point 2): in Compose 1.13.0 it selects only the blocks the document has drawn, so on a long document it would select, and copy, only part of it.
- **Context:** the three agents found nothing that stops the build. The architect read the code of Compose 1.13.0: Select all walks only the texts on screen; the built-in scrolling while a handle is dragged starts only once the finger leaves the document area, also scrolls wide tables and code blocks sideways, and the app cannot see a handle held still. The reviewers also found cases the design had not settled (the menu when the selection is too long, the selection after the editor opens, a second file while one loads, the list title when a block holds several passages) and visible texts the PO had not seen. Escaping CriticMarkup in the reviewer's own comment text, raised by two reviewers, is outside the security finding F9 and waits for a later version, since nothing new enters v0.3 after the design freeze.
- **Alternatives discarded:** (1) no sideways scrolling (custom code, and TalkBack to check again in wide tables), or no scrolling at the edge; (2) Comment kept in the menu, with message M2 on a tap, as v0.2.0 described; (5) one title for every case, "Comments on this passage (N)", or "Comments in this block (N)", a word the reviewer never sees; a Select all made by Glosa for Copy only, which would copy more than it shows selected; (7) a date before the feasibility task.
- **Consequences:** `docs/spec.md` reaches baseline with FR-89 as in (1), FR-12 (2), FR-104 (3), FR-105 (4), FR-52 and FR-53 (5), §5 (6), and FR-86 rewritten as "no Select all"; the Won't list gains Select all and loses the rule against sideways scrolling. If the feasibility task shows that a hostile document of 1 MB in a single table cannot be opened within NFR-25, the producer brings options to the PO, a new display limit first.
- **Note (2026-12-03):** point (6) named the Spanish TalkBack labels; the English ones, in the spec since baseline ("Selection: line N" and "Selection: lines N to M", "Language: …", and LA1, "Change it in the phone's settings"), were not named. The PO approved them as they are on 2026-12-03, after the code-freeze coherence review pointed out the gap.

---

### 2026-12-02 — Usage limits: one agent at a time, a context budget, session cut points

- **Status:** active
- **Decision:** to keep the work within the account's usage limits:
  - (1) the producer runs one agent at a time;
  - (2) each brief is self-contained: it copies the requirement rows, texts and interfaces the task needs and names the spec sections and files; a follow-up goes to the same agent, resumed, instead of a new one;
  - (3) the producer does small or mechanical tasks itself (manifest entries, test fixes, small items);
  - (4) every agent definition gets a context budget. A developer reads only the spec sections the brief names, and in the code the files it changes plus their direct callers and callees, anything else only if its report says why; it reads compiled library code only if the brief asks. The architect and the reviewers at the freeze points read without that limit. Reports are capped at about 600 words for developers and 1,000 for reviewers, except gaps, questions and anything suspicious, which go in full. A one-page private code map, kept by the producer, replaces exploring the code;
  - (5) the producer's session is cut at the end of each group of tasks, once `STATUS.md` and `TRACKER.md` are up to date, and the PO starts a new one; within a session, files are read by ranges and long outputs filtered.
- **Context:** on 2026-12-01 agents running two at a time hit the account's 5-hour limit twice. The tracker's figures: about 381k tokens for the new reading surface, 229k for its taps and TalkBack, 213k for the feasibility tests, about 270k for each spec-freeze reviewer and 78k to 125k for each core task; the producer's long session also sends its whole context again on every turn. The PO asked whether a budget would lower the quality of the code. The best findings of the day came from reading beyond the brief (an overflow in `SourceIndex`; how Compose 1.13's selection behaves), so the budget limits the spec and exploration, not the code a developer changes, and the reviewers keep reading in full.
- **Consequences:** tasks no longer run in parallel, so the build takes longer in elapsed time. The v0.3 retro compares the agents' figures before and after this entry (C14). `CLAUDE.md` (Process from v0.3, Agents) points here.

---

### 2026-12-02 — v0.3 target date: 2026-12-11

- **Status:** active
- **Decision:** v0.3 is published on Friday 2026-12-11. Milestones: the build ends by 2026-12-04; code freeze on 2026-12-07, after the reviewers, the device tests and the PO's long reading session; the release candidate runs on the PO's phone from 2026-12-08 to 2026-12-10; the release key signs and the release is published on 2026-12-11. If the plan slips, the date moves before anything is cut, and a Should is cut only if the PO decides it, as for v0.2.0.
- **Context:** the spec freeze left the date open until the feasibility task of the new reading surface reported (decisions.md 2026-12-01 — v0.3 spec freeze, point 7). It reported on 2026-12-01 with every check passed on Android 16 and 8.0, and by 2026-12-02 nine of the eleven build tasks were done; the producer proposed the date and the PO accepted it.
- **Consequences:** the Brief's time horizon (§11) gets the v0.3 line; the release checklist's work for v0.3 is planned against these dates.

---

### 2026-12-02 — v0.3 code freeze: three visible changes from the build

- **Status:** active
- **Decision:** three changes that came out of the v0.3 build, and change what the reviewer sees, are accepted into the spec as changes after baseline:
  - (a) the selection colour is the primary colour at 25 % opacity, lighter than v0.2.0's;
  - (b) the document area ends above the system navigation bar instead of scrolling under it;
  - (c) a tap opens a link or shows a passage's comments only on the text itself, not on the blank space after the end of the line.
- **Context:** the spec reached baseline on 2026-12-01 and the build found these while implementing it (TK-29, TK-30). A technical change that alters what the user sees goes back to the PO (decisions.md 2026-11-29 — v0.2.0 postmortem, C8). (a) is needed for accessibility: Material's default, 40 %, fails the contrast rule NFR-28 (a link on the selection 3.65:1 in the light theme; text on the highlight over the selection 3.72:1 in the dark theme); the cost is a slightly fainter selection. (b) comes from the new reading surface: the selection handles and the edge scrolling of FR-89 work within the document area, so it must end where the visible area ends; the cost is that the band behind the navigation bar no longer shows text while scrolling. (c) follows FR-11 and FR-15 literally and avoids opening a link or a comment by touching near a short line; the cost is that the blank space after a line that ends in a link no longer opens it. The PO accepted the three, and the producer explained their costs when the PO asked.
- **Alternatives discarded:** keeping Material's 40 % (breaks NFR-28); keeping the document under the navigation bar (the handles and edge scrolling would act on a hidden band); counting taps on the blank space after a line (more accidental opens, and the tap target would extend past the text).
- **Consequences:** the spec lists them under "Changes after baseline" (FR-11, FR-15, the Document view, §7) and NFR-38's comparison with v0.2.0 counts them as listed changes. The coherence reviewer reviews them with the rest at code freeze. If the PO's long reading session shows a problem with any of them, it comes back as a new decision.

---

### 2026-12-02 — v0.3 release candidate: "Glosa RC" beside the published app

- **Status:** active
- **Decision:** the build has a third type, `rc`: the release build with its own applicationId (`io.github.fredericgil.glosa.rc`) and name ("Glosa RC"), signed with the debug key. The PO installs it beside the published Glosa and uses it for the long reading session before code freeze and as the release candidate after it (decisions.md 2026-11-29 — v0.2.0 postmortem, C9). In it the PO reads only the documents a PO would read in this phase: the reviewers' findings that need a decision and v0.3's public texts.
- **Why:** the PO's phone holds v0.2.0 signed with the release key; a build with the same applicationId and another key cannot install over it, and uninstalling v0.2.0 would delete the PO's comments. The release key signs only once, at the end.
- **Consequences:** the two apps keep their data apart, and Android asks which one opens a file. The release APK is unchanged by the new type; the published v0.3.0 installs over v0.2.0 and keeps its data. The release checklist gets the release candidate step (TK-16).

---

### 2026-12-02 — v0.3 code freeze: the security review's findings

- **Status:** active
- **Decision:** from the code-freeze security review (🔴 0 · 🟡 4 · 🟢 2):
  - (1) link reference definitions and the info string of a code block's opening fence are drawn as visible text, so a selection across blocks cannot carry into the quote a line the reviewer has not seen. A definition shows as plain text, as written, like raw HTML (FR-09). A code block with an info string shows the whole string as a small label at the top of the block;
  - (2) each read of a received file runs on its own thread, so reads left behind by a provider that never returns cannot use up the shared pool and stop later opens;
  - (3) the annotated copy is written outside the storage thread, so a provider that hangs while saving it cannot hold back comment saves;
  - (4) a very long selection is measured on the Android 8.0 emulator before anything is decided about it;
  - (5) and (6), hardening: a fingerprint in the recents index is accepted only as 64 hex characters, and the Language row opens only a system app's screen.
- **Context:** finding 1 comes from v0.3's selection across blocks. The quote is the source text between the selection's two ends (§3.2), and these two kinds of line are in the source but not drawn, which breaks §3.4's promise that nothing the reviewer cannot see reaches the agent; v0.2's one-block selections could not contain them. The PO's documents come from the AI agent, so the practical risk for the PO is low, but Glosa is public. Finding 3 could lose comments in rare cases; finding 2 needs a malicious app and affects availability only. The producer recommended fixing the three; the PO chose to fix them.
- **Alternatives discarded:** for (1), accepting it as an extension of F11's residual risk (the export already marks quotes as data); showing the whole quote in the editor (the reviewer would still have to notice the hidden line); marking undrawn lines in the export (the reviewer still would not see them). For (2) and (3), accepting the risk.
- **Consequences:** (1) is a visible change: the spec gets two requirements as changes after baseline, and NFR-38's comparison counts it as a listed change; documents with reference-style links show their definitions. (2), (3), (5) and (6) change nothing the reviewer sees. The public audit `docs/verification/v0.3_security_audit.md` records the findings and their outcome. The architect, accessibility and coherence reviewers run after the fixes.
- **Resolution (2026-12-02):** the fixes are in FR-108, FR-109 and the display limits L3 and L5 (spec, changes after baseline), and in the code with tests that fail before each fix. A link reference definition is drawn in a code block like raw HTML, so a long one passes the right edge with the fade (FR-61) and is read by scrolling sideways, as any long line of code can be. The PO kept it that way, rather than wrapping definitions, which would not cover lines of code; the public audit records it as a residual risk.
- **Resolution (2026-12-02, finding 4):** measured on the Android 8.0 emulator (384 MB of heap) with the finger held in the band where dragging scrolls, for 8 minutes per document (`LongSelectionTest`, run on request): no crash and no ANR. Memory and the work per frame grow with the selected blocks, about 35 to 40 KB per block: 4,680 one-letter paragraphs took 186 MB, and 3,300 paragraphs of about 100 characters 157 MB. Extrapolated, memory runs out at about 9,000 to 10,000 selected blocks, after roughly 35 to 60 minutes of dragging at the edge; comments are saved as they are written, so none is lost. The PO accepted the finding with these numbers, recorded in the public audit and the verification report. Stopping edge scrolling once a selection is too long to comment goes to the backlog for v0.4.

---

### 2026-12-02 — v0.3 code freeze: the architect's review

- **Status:** active
- **Decision:** from the code-freeze architect review (🔴 0 · 🟡 1 · 🟢 5):
  - (1) a table row's cells beyond the header's count are shown as written, after the row's other cells (FR-110). GFM leaves them out, but they stay in the source, so a selection across rows could carry into the quote a cell the reviewer never saw. Links and images with no visible text stay as they are;
  - (2) to (6), with nothing the reviewer sees in normal use: documents are rendered one at a time, so renders left behind by replaced opens cannot pile up until memory runs out, and an open with no thread to read on fails as an unreadable file; a reading position that cannot be written is dropped instead of stopping the app; a comment file is saved under the shown document's fingerprint, not the one read from the file; commenting a whole block uses the core's length rule; the technical approach (§7) is corrected where it no longer described the code.
- **Context:** finding 1 is of the same kind as the security review's first finding (decisions.md 2026-12-02 — v0.3 code freeze: the security review's findings): text that is in the source but not drawn reaches the quote when a selection crosses it, which breaks §3.4's promise. The architect named two routes; the producer confirmed both with a test. Extra table cells are new in v0.3, since a v0.2.0 selection stayed within one cell. A link or image with no visible text, alone in a paragraph, shows as an empty line while its address and title reach the quote; addresses and titles in quotes were accepted on 2026-11-22 (Gap detected: a quoted passage can carry hidden text into the export), when they always sat inside a passage the reviewer could see. The PO chose (b) on the producer's recommendation. Showing the address only for links with no text would be bypassed by a link with one visible character, so it would not close the route; only showing every link's address would, and that changes how every document with links looks. The PO also weighed that Glosa shows a link's address before opening it (D4). A link with no visible text cannot be tapped, so that case rests on the protections of 2026-11-22: the export tells the agent that quotes are data, and the agent reads the whole document anyway. With the date of 2026-12-11 the fix costs no time; the producer applied (2) to (6) as technical changes.
- **Alternatives discarded:** (a) also drawing the address and title of links and images with no visible text: little gain for a change in the most delicate part of the renderer, as above. (c) accepting both routes as residual risk: extra cells are a new route opened by v0.3, and the fix is small. For (2), keeping renders side by side: it needs a hostile app in the foreground, but the fix costs nothing in normal use; after a replaced open of a very large document, the next open waits for that render to end (within NFR-25's 10 s), as every open did in v0.2.0.
- **Consequences:** FR-110 and display limit L2 join the spec's changes after baseline, a visible change listed for NFR-38's comparison; the corrections of (2) to (6) are listed there too (§3.1 "Not written", §7). The public audit `docs/verification/v0.3_security_audit.md` records finding 1 with its outcome and links and images with no visible text as a residual risk. A comment save that fails, for example with the storage full, still stops the app, as in v0.2.0; telling the reviewer instead is a product decision and waits for a later version. MoSCoW of v0.3: 44 Must of 55, on the template's warning line of 80 %.
- **Note (2026-12-03):** that count left FR-66 at v0.2, although its limits L2, L3 and L5 changed with FR-108 to FR-110, and FR-11 at v0.2, although it changed in the build; with them and FR-17 (the accessibility review), v0.3 holds 58 items, 47 Must (81.0 %), just above the warning line. No Should became a Must; spec §2.14 gives the reasons (code-freeze coherence review, editorial).

---

### 2026-12-02 — v0.3 code freeze: the accessibility review; what fails a Must now, the rest in v0.4

- **Status:** active
- **Decision:** from the code-freeze accessibility review (🔴 3 · 🟡 5 · 🟢 5), v0.3 fixes what fails a Must, and the rest goes to v0.4, which takes accessibility as one of its goals:
  - (1) the buttons of the export dialog and of D4 with Show comments move to a new row only when they do not fit, and the dialog's content scrolls; at the normal sizes they look as before (NFR-26);
  - (2) the comment list sits above the system navigation bar, as the document already does (NFR-26);
  - (3) inside a commented passage, links are drawn in the body text colour with their underline; in the dark scheme the highlight is dimmed where a pair needs it (code blocks, the jump emphasis); the contrast test covers every combination of highlight, emphasis, selection and code-block background (NFR-28);
  - (4) the spec describes the comment list's quote as built: one line of the first 80 characters, with all 80 read by TalkBack;
  - (5) known limitation of v0.3, recorded in the verification report once checked with TalkBack by hand: links in the document text cannot be opened with TalkBack (since v0.1);
  - for v0.4: a TalkBack action to open each link, a spoken confirmation after saving, editing or deleting a comment, the error view announced, document headings as headings, a list marker read with its item, table cells with their row and column, a label for what tapping a comment does and its line range spoken in words, and the quote on up to three lines; the UI designer covers TalkBack from v0.4's design phase, not only the review at the end.
- **Context:** the review ran on captures of every view taken on the Android 16 emulator by an instrumented test (`A11yCaptureTest`, run only on request), in English and Spanish, at the normal sizes and at the largest system font with the in-app size at 150 %, in both schemes. TalkBack labels, reading order, live regions, touch targets and v0.3's texts matched the spec in both languages. Two Musts failed: NFR-26, because in Spanish at the largest sizes the export dialog breaks its button labels inside words and clips "fichero", so sharing as text and sharing as a file look the same, and the comment list scrolls under the navigation bar, so that one of its lines sits over the Back key; and NFR-28, because pairs the contrast test did not cover are below 4.5:1 (a link in a commented passage while selected: 4.29 light, 3.48 dark; during the jump emphasis: 4.30 light, 3.51 dark; code text in a commented passage while selected, dark: 3.46). The producer confirmed both, the second by an independent computation. Code freeze admits fixes of a Must that fails (the rule for after the code freeze, which falls on 2026-12-07; the PO applied it to this review's findings). D4's buttons share the export dialog's layout problem and get the same fix. The other findings fail no Must, and most need new texts, which would reopen the product copy after design freeze. The PO first chose to fix everything; the producer's estimate was one to one and a half days, with a short addendum to the product copy for the new texts, the release on 2026-12-11 or a day or two later, and changes to the new reading surface that would need NFR-25's memory measured again on Android 8.0. The PO then preferred to keep v0.3 to what is fundamental, so that v0.4 can make accessibility thorough.
- **Alternatives discarded:** everything in v0.3: new texts after design freeze and changes to the reading surface at code freeze put the date at risk for findings that fail no Must. The TalkBack link action in v0.3, as the one 🔴 not tied to a Must: it needs a new text and touches every text of the reading surface; the gap has existed since v0.1 and no reviewer reported it before, so it is recorded instead of rushed. Contrast in v0.4: NFR-28 is a Must, and the fix is small. One button per row in every size: the dialogs would change at the normal sizes, where they work.
- **Consequences:** (1) to (4) join the spec's changes after baseline; (1) to (3) are visible changes listed for NFR-38's comparison, approved by the PO in this decision. The captures are taken again after the fixes, adding the views the review found missing: a long document name, an empty comment list, D4 with W1 or W2 and a long address, and a selection over a commented passage. The verification report records the TalkBack link limitation. The v0.4 items go to the tracker as an epic; v0.4's scope is still to be decided. The coherence reviewer reads these changes with the other changes after baseline. The review's raw report stays private, like the other reviews.

---

### 2026-12-03 — TalkBack checked on the emulator, with TalkBack built from its source

- **Status:** active
- **Decision:** v0.3's TalkBack checks by hand run on the Android 16 emulator with TalkBack built from Google's published source (version 16.2), instead of on the PO's phone. The producer drives it with real touch gestures and reads what it says from a log, through a speech engine that only records the text; nothing is heard. The PO's phone keeps one check that needs it: whether the phone's keyboard still pastes the copied export (FR-96).
- **Context:** the PO asked the producer to run the checks instead of following a guide on the phone. On 2026-11-28 building TalkBack was set aside as hours of work for one check (decisions.md 2026-11-28 — NFR-09: what each view gives to TalkBack is inspected on the emulator); now there are about a dozen checks, and the accessibility work left for v0.4 will need TalkBack again (decisions.md 2026-12-02 — v0.3 code freeze: the accessibility review; what fails a Must now, the rest in v0.4). Installing TalkBack from a store needs an account on the emulator, and from a download site is not safe.
- **Consequences:** the verification report gives the TalkBack version and how it was driven, and says what this cannot show: how the labels sound, and TalkBack versions or settings other than this build's. NFR-09's method does not change. The same set-up serves v0.4's accessibility work.

---

### 2026-12-03 — v0.3 code freeze: edge scrolling moves with the finger, not on its own

- **Status:** active
- **Decision:** FR-89 stays as built in v0.3: while a selection handle is dragged within 48 dp of the top or the bottom edge, the document scrolls a step each time the finger moves, and a finger held still stops the scrolling. The verification report records the limitation; the spec does not change. Scrolling on its own while the finger rests at the edge goes to the backlog for v0.4, next to stopping edge scrolling once a selection is too long to comment.
- **Context:** the product copy said that holding a handle near the top or the bottom would scroll the document, and that if the build could not do it the case would come back to the PO before deciding. The by-hand checks of 2026-12-03 found that the scrolling comes from Compose bringing the dragged handle into view, so it advances only with the finger's movement. On the Android 16 emulator, with about fifteen one-pixel moves per second, a selection grew from the first screen of the 40 KB fixture to its third in 13 seconds; with no movement it stopped. On the PO's phone, with a check file of 40 numbered paragraphs, the document stopped while the finger was still and scrolled again after a small movement; the selection reached about paragraph 15, beyond the 4,096-character limit of a comment. FR-89's demonstration, from the first screen to the third without lifting the finger, passes on both devices.
- **Alternatives discarded:** scrolling on a timer while the handle rests in the edge band, in v0.3: the app's own scrolling on the new reading surface four days before the code freeze, with NFR-25's memory measured again on Android 8.0, for a Should that passes its demonstration.
- **Consequences:** the verification report gives FR-89's result on both devices, with the limitation. The backlog gets the v0.4 idea. FR-89 and its verification method are unchanged.

---

### 2026-12-04 — Signed releases: a minisign signature next to each APK

- **Status:** active
- **Decision:** from v0.3.0, each GitHub release carries a minisign signature of its APK (`glosa-<version>.apk.minisig`), made with a key of its own that the PO creates and keeps, protected by a passphrase. The public key goes in the README, next to the signing certificate's fingerprint. v0.2.0's APK gets its signature file too: its release was published before release immutability was switched on, so a file can still be added to it.
- **Why:** OpenSSF Scorecard's Signed-Releases check looks only for signature or provenance files among a release's files, not at the APK's own signature, so it scored 0 (decisions.md 2026-11-30 — Repository security for v0.3, point 3). A signature file in every release gives 8 of 10. Provenance would give 10, but it needs the APK built by a GitHub workflow, and the release key never reaches GitHub. The real gain in security is small, since the APK's own signature already shows who signed it; the minisign file also lets a downloader check the APK with one command, without the Android SDK tools. The producer proposed four options with a recommended default, and the PO chose it.
- **Alternatives discarded:** an SSH signature, which gives the same score but is harder for a downloader to check; a Sigstore signature made by a workflow, which needs write access to releases and which anyone who took over the account could also make; GPG, the heaviest to use; no signature file, which leaves the check at 0.
- **Consequences:** the release work gets two steps: the PO creates the key once, and signs each APK with it after the release key; the signature file is attached to the draft release with the APK and its checksum. The README's check section gets the public key and the command. Losing this key would not stop updates, unlike the release key. The release checklist gives Signed-Releases with this method (RC-11).

---

### 2026-12-04 — CodeQL from a workflow instead of GitHub's default setup

- **Status:** active
- **Decision:** CodeQL runs from a workflow in the repository, `.github/workflows/codeql.yml`, instead of GitHub's default setup, which is switched off. The workflow keeps the default setup's languages (Kotlin and Java, GitHub Actions, Python), build modes and categories. It runs on every push to `main` and once a week, pins every action to a verified commit and uses no cache.
- **Why:** OpenSSF Scorecard's SAST check scored 0 although CodeQL analysed every push. Scorecard detects CodeQL only through `github/codeql-action` in a workflow, or on merged pull requests, and Glosa has none (decisions.md 2026-11-30 — Repository security for v0.3, point 3). GitHub does not run both setups at once. The workflow was tried first on a branch, with its results not uploaded, and it built and analysed the app. The producer proposed the change, and the PO accepted it.
- **Consequences:** the workflow builds the app on GitHub, without the release key. Dependabot keeps its actions up to date. RC-04's CodeQL run on the release commit is this workflow's. If the workflow stops working, the default setup can be switched on again.

---

### 2026-12-04 — Contributions: issues only, no pull requests for now

- **Status:** active
- **Decision:** problems and ideas come through GitHub issues, security problems through private reporting (SECURITY.md), and pull requests are not accepted for now. `CONTRIBUTING.md` says so.
- **Why:** the OpenSSF Best Practices badge, one of the Scorecard follow-ups for v0.3 (decisions.md 2026-11-30 — Repository security for v0.3, point 3), requires public information on how to suggest improvements and how to contribute, including whether pull requests are used, and nothing public said it. Every change starts in the spec and goes through its reviews before any code is written, and the project has one maintainer, so outside code would either skip that process or add review work the project cannot take on. The producer proposed issues only, and the PO chose it over accepting pull requests that follow an agreed issue.
- **Consequences:** the badge's two required criteria on contributing are met; the recommended one on requirements for contributions is left unmet, with this reason. Scorecard's Code-Review and Contributors checks stay at 0, as before. The choice can be revisited if someone offers to contribute.

---

### 2026-12-04 — Best Practices badge: in progress, not passing

- **Status:** active
- **Decision:** Glosa registers for the OpenSSF Best Practices badge and answers as unmet the two required criteria on what its primary developer knows: how to design secure software, and the common errors in this kind of software. The badge stays "in progress" instead of "passing". The other criteria are answered from the repository as it is, and SECURITY.md keeps "no fixed response time", although a passing badge would need a first answer to every vulnerability report within 14 days.
- **Why:** both criteria ask about a primary developer, which the PO reads as a person. Glosa's code is written by an AI agent under the PO's direction, so under that reading neither criterion is met, even though the design, the security requirements and the audit and independent review of each public release apply what they describe. The producer proposed answering met and saying how; the PO chose unmet.
- **Consequences:** Scorecard's CII-Best-Practices check gives 2 instead of 5, which lowers the total by less than 0.1. This check applies but does not pass, an exception to decisions.md 2026-11-30 — Repository security for v0.3, point 3, and the release checklist says why.

---

### 2026-12-05 — v0.3.0's container checks run on the code-freeze commit

- **Status:** active
- **Decision:** the release checklist's checks that run in containers ran for v0.3.0 on 2026-12-05, on the code-freeze commit `858695a` and its unsigned release APK, and count for the tag `v0.3.0`: gitleaks (RC-04 (1), RC-05), osv-scanner (RC-04 (2)), MobSF (RC-04 (4)), and F-Droid's build, scanner and lint (RC-02, RC-03). Docker access is not switched on again on release day.
- **Why:** the checks could run on 2026-12-05, earlier than the dates planned. After code freeze the app's code and build change only for a blocking defect, and the commits that follow change only documents, which the privacy word list and the privacy reviewer check before every push. The producer proposed it, and the PO accepted it.
- **Consequences:** RC-02's and RC-03's results name `858695a`, not the tag. On release day, `git diff 858695a` on the tagged commit must show no change to the app's code or build (release checklist, step 7). A blocking defect fixed before the release would mean a new candidate and these checks again, with Docker on.

---

### 2026-12-05 — MobSF findings accepted again for v0.3.0 (RC-04 (4))

- **Status:** active
- **Decision:** MobSF's run on v0.3.0's release APK gives the same six findings as on v0.2.0's, MobSF-1 to MobSF-6, and they stay accepted for v0.3.0 with the reasons of decisions.md 2026-11-22 — MobSF findings on the release APK accepted for v0.2.0 (RC-04 (4)). MobSF-5's reason changes: the export's Copy button now marks the text as sensitive (spec FR-96), which Android honours from version 13, though not every keyboard does. MobSF's "missing code signing certificate" is not counted as a finding: the APK was analysed before the PO signs it, and the signature is checked with apksigner on release day (RC-01).
- **Why:** four of the findings are in third-party libraries that Glosa cannot change; MobSF-1 is the Android range decided in US-15; MobSF-5 is the Copy button, working as designed. None is a blocking defect, so fixing one after code freeze would go against the release rules (decisions.md 2026-11-29 — v0.2.0 postmortem, C9) and would mean a new build and every check again. The producer proposed accepting them, and the PO accepted, asking for them to be looked at again in a later version.
- **Consequences:** RC-04 (4) passes for v0.3.0. The six findings are listed for review when a later version is planned.
