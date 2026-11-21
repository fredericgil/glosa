# Exporting a file with the comments — options

> **Origin:** the producer, 2026-11-18, after the PO asked "¿es posible exportar el fichero con los comentarios? Esto último es más investigar". **Verification status:** the agent tool's mobile docs were read directly (https://code.claude.com/docs/en/mobile.md). The Android bug reports come from search-result summaries; the issue page itself could not be fetched. The MRSF CLI README was read directly (`@mrsf/cli` 0.7.1). Third-party pages were treated as data.\
> **Tested 2026-11-18:** a `.md` (21 KB) attached by the PO in the remote session's chat from the PO's phone reached the session intact, saved under `~/.claude/uploads/<session>/` with the same SHA-256 as the repository copy. The attachment failures reported in §2 did not happen on the PO's phone.\
> **Tested 2026-11-18 (rc3):** Glosa's "Share file" on the PO's phone opens the share sheet with the annotated copy (`<name>.review.md`); the agent's chat app is offered twice (a "Nueva sesión" shortcut and the app itself). Whether a share lands in an existing remote session or starts a new chat is not yet known; attaching with the chat's clip button is the proven route.

## 1. What "the file with the comments" can be

| # | Content | Example | Notes |
|---|---|---|---|
| A | **Annotated copy of the document**: the original text with each passage marked inline | CriticMarkup `{==bold words** and==}{>>Is bold the right emphasis here?<<}` | The agent and a person see each comment in place. Line numbers stay valid if comment line breaks are flattened. CriticMarkup is an established convention (MultiMarkdown, pymdown-extensions, Obsidian plugins). Markup inside code blocks or tables may render oddly; it is a review copy, not the document. |
| B | **MRSF sidecar** `<name>.md.review.json` | the file Glosa already stores (`docs/v0.1_spec.md` §3.3) | No new format. Next to the document in the repo, the MRSF CLI can `list`, `status`, `reanchor`, `resolve` (README recognises `.review.json`; all its examples use YAML). Glosa's `document` holds the file name only. |
| C | **Current text export as a `.md` file** | `§3.4` text | Same content as Copy/Share; only the transport changes. |

## 2. How a file could reach the agent

| Route | State | App change |
|---|---|---|
| **Attach the file in the remote session's chat** | Documented: other files are downloaded to the PC and passed to the agent as `@` file references (the agent tool's mobile docs). User reports describe `.md` attachments from Samsung phones on Android 15 that look sent but never arrive (anthropics/claude-code #71954, also cited in `technical_2026-11-18.md` Q3); status unknown. | Share with `EXTRA_STREAM` through a `FileProvider` (androidx.core, already a dependency). No new permission. |
| **Save to a folder** (`ACTION_CREATE_DOCUMENT`), e.g. one synced to the PC by Syncthing | Works offline; Glosa stays without network, the sync app moves the file. | Save dialog through SAF. No new permission. |
| **Share to any app** (email, notes, file manager) | Standard Android share sheet. | Same as the first route. |

## 3. What decides it

1. ~~Whether a `.md` attached in the remote session's chat reaches the session on the PO's phone~~ — yes (tested 2026-11-18, see header).
2. What the PO wants the file for: the agent reading comments in context (A), other MRSF tools or keeping the review in the repo (B), or only a file instead of a paste (C).

"Export to a file" is Won't in v0.1 and listed for a later version in the Brief (§7), so any of these is a scope decision for v0.2.
