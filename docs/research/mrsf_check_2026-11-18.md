# MRSF v1.0 — rules used by md_editor, checked against the primary source

> **Origin:** the producer, 2026-11-18, after spec-reviewer finding #1. **Source:** `MRSF-v1.0.md` at commit `bcbd15be8703a26a5c9f8cebabbbd3626fd2e74e` (2026-11-03), https://raw.githubusercontent.com/wictorwilen/MRSF/bcbd15be8703a26a5c9f8cebabbbd3626fd2e74e/MRSF-v1.0.md. Read directly; section numbers refer to that file.\
> **Status:** verified. The spec calls itself "Draft"; its text states no licence, and the repository is MIT.

| Rule used in `docs/v0.1_spec.md` | MRSF says | Section |
|---|---|---|
| Lines are 1-based; `end_line` is inclusive and ≥ `line` | "Lines are 1-based"; `end_line` "Ending line number (inclusive); MUST be ≥ line" | §2, §7.1 |
| Columns are 0-based UTF-16 code units within the line; `end_column` is exclusive | "columns are 0-based UTF-16 code-unit offsets within each line … Column ranges are half-open" | §2, §7.1 |
| `selected_text` ≤ 4096 characters | "MUST NOT exceed 4096 characters"; parsers "SHOULD reject" longer values | §6.2, §10 |
| `selected_text_hash` = lowercase hex SHA-256 of the UTF-8 bytes | "MUST be the lowercase hex digest of the UTF-8 encoded `selected_text` value" | §6.2 |
| Required per comment: `id`, `author`, `timestamp`, `text`, `resolved` | listed under "6.1 Required Fields" | §6.1 |
| `id` is a string, UUIDv4 recommended | "MUST be a string; SHOULD be collision-resistant (e.g., UUIDv4 or ULID)" | §6.1 |
| `timestamp` is RFC 3339 with a timezone offset | "ISO 8601 / RFC 3339 … MUST include timezone offset" | §6.1 |
| `author` follows "Display Name (identifier)" | "SHOULD follow the convention `Display Name (identifier)`" | §6.1 |
| Unknown `x_*` fields are kept on rewrite | "Conforming tools MUST preserve and round-trip unknown `x_*` extension fields" | Status of This Memo |
| Top-level `x_` fields are allowed | "Parsers MUST treat unknown fields as ignorable extensions"; `x_` "reserved for non-standard, tool-specific extensions". No restriction to comment level. | §10 |
| Unknown major versions are rejected | "Tools MUST reject unknown major versions" | Status, §5 |
| `document` is the path from the repository root | "the relative path from the repository or workspace root … including the full filename" → md_editor deviates (file name only) | §4 |

**Correction:** `docs/research/alternatives_2026-11-18.md` §4 says the four position fields are "0-based, UTF-16". Only the columns are; lines are 1-based.
