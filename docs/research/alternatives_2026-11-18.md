# Alternatives research — Markdown review with comments on Android, and agent-feedback tools

> **Origin:** `alternatives-researcher` subagent launched by the producer, 2026-11-18. Supporting material, not a spec document. Condensed by the producer from the agent's report: the findings are kept, and some table rows and sources are shortened.\
> **Correction 2026-11-19:** checked against primary sources in `docs/research/source_check_2026-11-19.md`. Readwide and LxReader do have passage notes or comments on Markdown, so the summary line "No Markdown reader or editor on F-Droid has passage comments or highlights" and the line "Also checked, no passage comments" are wrong for those two apps. Episteme does export annotations. The body below is kept as it was written.\
> **Edited 2026-11-23:** the PO's belief in §2 is stated in the third person, and the agent provider's name and products are replaced by neutral words, under the project's conventions (decisions.md 2026-11-22 — Public records state the PO's decisions as facts; 2026-11-19 — PO decisions on the v0.2.0 spec review, point 10). Nothing else changed.\
> **Verification status:** the agent read listings, READMEs, docs and source code through a fetch tool. It installed and ran nothing. Its "unverified" marks are kept. The producer has not re-checked the claims. Third-party content was treated as data; one F-Droid RFP page contained instructions, which were ignored.

## 1. Summary

- **No Markdown reader or editor on F-Droid has passage comments or highlights.** The agent checked 9: Markor, PilcrowMD, MarkReader, Markleaf, Fossify Documents, RZR, Readwide, Book's Story, LxReader.
- **Some FOSS e-book readers open `.md` and annotate without writing to it, with caveats:**
  - KOReader (F-Droid, AGPL-3.0) opens `.md` as raw text. Rendering needs a conversion that writes a new `.md.html` file, and that renderer shows no tables or task lists.
  - Episteme Reader (F-Droid, AGPL-3.0-only, Kotlin/Compose) — highlights on Markdown are inferred from code, not tested. No readable export of those notes was found.
  - Readest (AGPL-3.0) has Markdown, highlights, notes and export on Android, but is not on F-Droid.
- **Tools for giving feedback on AI-agent documents run only on a computer.** Plannotator, Crit, PlanBridge and open-plan-annotator are MIT/Apache and send comments straight back to the coding agent. Phone use always needs a network: Tailscale (Plannotator), an upload service (Crit) or a paired desktop (AgentsRoom). None runs offline on Android.
- **An open sidecar format for review comments on Markdown exists: MRSF v1.0 ("Sidemark", draft).** Comments go in `<doc>.review.yaml` (JSON equivalent), anchored to source positions. It defines re-anchoring and orphans, and ships a CLI, an MCP server, a VS Code extension and a skill for an AI coding agent. There is no Android implementation.
- **No Kotlin/Compose FOSS project combines Markdown rendering with passage annotation.** Rendering-only candidates: PilcrowMD (GPL-3.0-or-later, Markwon), Book's Story (GPL-3.0-only, commonmark-java), Markleaf (Apache-2.0, commonmark-java + Compose). Episteme's annotation code is AGPL-3.0-only, which the FSF calls "technically not compatible with GPLv3 in a strict sense".

## 2. PO belief checked

**Belief:** the PO believed that no existing free-software Android app let a reviewer comment on a rendered Markdown document without modifying it and export the comments.

**Verdict: partially true.**
- **Confirmed** for Markdown-specific apps: none of the F-Droid Markdown readers or editors has comments or highlights.
- **Caveated counterexamples:**
  - KOReader: no rendering without a conversion file; exports carry rendered text and pages, not source positions.
  - Episteme: probable, but untested on `.md`, and a readable export was not found.
  - Readest: not on F-Droid, and its export format is unverified.
  - Obsidian + plugins (Margin Comments, Sidemark): works on mobile, but Obsidian is not free software.

## 3. Comparison

### 3a. Android apps

| Name | Licence | F-Droid | Last release | Renders MD | Passage comments | Writes the .md? | Export | Source |
|---|---|---|---|---|---|---|---|---|
| KOReader | AGPL-3.0-only | yes | v2026.07.1 (2026-08-03) | only after conversion to `.md.html` | yes | no (`.sdr` sidecar) | TXT, HTML, MD, JSON | https://koreader.rocks/user_guide/ |
| Episteme Reader | AGPL-3.0-only | yes | 1.0.59-oss (2026-11-13) | yes (md4c → EPUB reader) | inferred from code | no | readable export not found | https://f-droid.org/en/packages/com.aryan.reader.oss/ |
| Readest | AGPL-3.0 | no | v0.12.20 (2026-11-05) | yes | yes | not stated | exists; format unverified | https://github.com/readest/readest |
| Markor | Apache-2.0 | yes | 2026.10.0 | yes (view mode) | no (editor) | n/a | n/a | https://f-droid.org/en/packages/net.gsantner.markor/ |
| PilcrowMD | GPL-3.0-or-later (+ EPL-2.0 exception) | yes | 1.1.4 (2026-11-17) | yes (Markwon) | no | n/a | n/a | https://github.com/pilcrowmd/pilcrow |
| MarkReader | GPL-3.0-only | yes | 1.1.1 (2026-11-09) | yes (markdown-it) | no | n/a | n/a | https://github.com/usamaiqb/mark-reader |
| Markleaf | Apache-2.0 | yes | 2.72.0 | yes (commonmark-java + GFM, Compose) | no | opens read-only | n/a | https://github.com/jeiel85/markleaf-android |
| Book's Story | GPL-3.0-only | yes | 1.8.0 | yes (commonmark-java) | no | n/a | n/a | https://github.com/Acclorite/book-story |
| Obsidian + Margin Comments | proprietary app + MIT plugin | no | plugin v1.2.0 | yes | yes, threads, resolve, mobile | no (`.margin-comments/` JSON) | none documented | https://community.obsidian.md/plugins/margin-comments |
| AgentsRoom (phone app) | not stated (commercial) | no | not verified | yes | yes | not stated | sent to the agent through a paired computer | https://agentsroom.dev/features/plan-review |

Also checked, no passage comments: LxReader, Fossify Documents, Readwide, RZR. Anx Reader annotates, but does not read `.md`.

### 3b. Feedback tools for AI-agent documents

| Name | Licence | Platform | How comments reach the agent | Phone | Last activity | Source |
|---|---|---|---|---|---|---|
| Plannotator | Apache-2.0 / MIT | local browser UI, CLI, VS Code | plugins, hooks, commands for about 10 coding agents, this project's among them; MCP | through `--tailscale` (no login or per-request auth); phone layouts in v0.29.0 | v0.29.0, 2026-11-18; 13.4k stars | https://github.com/backnotprop/plannotator |
| Crit | MIT | Go binary, local browser | `/crit` command; review file | not mentioned; optional upload to crit.md | 2026-11-18 | https://github.com/tomasz-tomczyk/crit |
| PlanBridge | MIT | macOS/Linux, browser | Markdown on stdout; hooks for this project's coding agent | not mentioned | 2026-11-17 | https://plan.contextbridge.ai/ |
| open-plan-annotator | MIT | Linux/macOS | plugin for this project's coding agent and others | not mentioned | 2026-10-17 | https://github.com/ndom91/open-plan-annotator |
| markdown-review (rwoll) | MIT | CLI, VS Code | stdout, file, JSON | responsive UI | archived 2026-11-02 | https://github.com/rwoll/markdown-review |
| MRSF / Sidemark | repo MIT; spec licence not stated; draft | CLI, MCP server, VS Code, Rust SDK | sidecar read through MCP or CLI | no mobile tool | 2026-11-04 | https://raw.githubusercontent.com/wictorwilen/MRSF/main/MRSF-v1.0.md |
| The agent provider's cloud documents | commercial | web, desktop, mobile | mentioning the agent in a comment | yes | n/a | https://support.claude.com/en/articles/16923645-get-started-with-claude-docs |

Also found: caret, md-review, claude-review (inactive since 2025-11-20), Redline Mark, Annotate Markdown Preview, Markdown Annotate (all desktop or VS Code). Plan review is also built into this project's coding agent's VS Code extension and Google Antigravity, but only for their own plans.

### 3c. Reusable code and GPL-3.0-or-later compatibility

| Project / library | Licence | Stack | Useful part | Compatibility |
|---|---|---|---|---|
| Markleaf | Apache-2.0 | Kotlin, Compose, commonmark-java + GFM | Compose rendering of commonmark | compatible |
| PilcrowMD | GPL-3.0-or-later + EPL-2.0 exception | Kotlin, Compose, Markwon views | rendering; outside contributions not accepted | same licence; EPL-2.0 parts rely on the exception |
| Book's Story | GPL-3.0-only | Kotlin, Compose, commonmark-java 0.26.0 | rendering | usable; the combination becomes GPL-3.0-only (agent's assessment) |
| Episteme | AGPL-3.0-only (CLA) | KMP + Compose, md4c | highlights with text-quote locator | not compatible in a strict sense (FSF) |
| commonmark-java | BSD-2-Clause | Java | parser with source positions | compatible |
| multiplatform-markdown-renderer | Apache-2.0 | Compose | GFM rendering; no selection support documented | compatible |
| MRSF v1.0 | repo MIT; spec licence unclear | YAML/JSON | sidecar schema, re-anchoring, orphans | spec licence unclear |

## 4. Notes relevant to md_editor

- **MRSF fields:** required `mrsf_version`, `document` and `comments`. Each comment has:
  - position: `line`, `end_line`, `start_column`, `end_column` (0-based, UTF-16);
  - text: `selected_text`, `selected_text_hash` (SHA-256), `anchored_text`.

  Re-anchoring order: exact text, then line/column, then context, then orphan ("MUST NOT silently discard orphaned comments"). Comments are anchored to the Markdown source, not to the rendering.
- **Plannotator:** annotates any Markdown file and returns structured feedback to the coding agent. On the phone it needs Tailscale on both devices, and its docs warn: "Plannotator does not add a login screen or per-request authentication." Optional encrypted share links expire after 7 days.
- **Annotate Markdown Preview** (VS Code) uses `exact` / `prefix` / `suffix` / `lineHint` in a sidecar, with orphan handling. **Markdown Annotate** (VS Code) exports highlights as Markdown with line numbers. Both are close to md_editor's export idea.

## 5. Gaps observed (descriptions, not proposals)

1. No F-Droid Markdown reader or editor has passage comments.
2. The FOSS apps that annotate `.md` are e-book readers. They anchor to internal positions (pages, xpointers, CFIs), and their exports are reading notes with rendered text, not source locations.
3. Agent-feedback tools exist only on computers; phone access needs a network (Tailscale, an upload service, a desktop relay).
4. Formats built for agents (MRSF, Plannotator's feedback, Crit's review file) have no Android implementation.
5. No app combines Android "Open with"/share, comments on rendered text, and a quote + comment export.
6. No Kotlin/Compose FOSS project already combines Markdown rendering and passage annotation.

## 6. Unverified or uncertain

- Nothing was run: highlights on `.md` in Episteme are inferred from code, Readest's export format comes from a Reddit comment, and KOReader's missing tables come from reading its code.
- MdViewer (Play Store) may offer coloured highlights; its page could not be read.
- AgentsRoom: licence, offline behaviour and store listing not verified.
- Plannotator: the licence differs between the GitHub API (Apache-2.0) and the README (Apache-2.0 or MIT); phone support appears only in release notes.
- FSF compatibility statements were read from a mirror, because gnu.org was unreachable.
- Play Store and IzzyOnDroid were not searched exhaustively.

## 7. Key sources

- F-Droid searches: https://search.f-droid.org/?q=markdown&lang=en (pages 1–6), "markdown reader", "annotate", "markdown annotation", "highlights notes export".
- https://koreader.rocks/user_guide/; https://github.com/koreader/koreader
- https://github.com/Aryan-Raj3112/episteme
- https://github.com/readest/readest
- https://github.com/pilcrowmd/pilcrow; https://github.com/jeiel85/markleaf-android; https://github.com/Acclorite/book-story; https://github.com/usamaiqb/mark-reader
- https://github.com/backnotprop/plannotator; https://docs.plannotator.ai/open-source/tailscale
- https://github.com/tomasz-tomczyk/crit; https://plan.contextbridge.ai/; https://github.com/ndom91/open-plan-annotator
- https://raw.githubusercontent.com/wictorwilen/MRSF/main/MRSF-v1.0.md; https://sidemark.org
- https://community.obsidian.md/plugins/margin-comments; https://community.obsidian.md/plugins/sidemark
- https://agentsroom.dev/features/plan-review
- https://support.claude.com/en/articles/16923645-get-started-with-claude-docs
- FSF licence list (mirror): https://www.southampton.ac.uk/~qs2g22/mirror/www.gnu.org/licenses/license-list.html
