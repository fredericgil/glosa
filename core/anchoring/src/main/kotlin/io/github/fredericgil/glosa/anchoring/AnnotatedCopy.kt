// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

/**
 * The annotated copy (docs/spec.md §3.5): the document text with each comment in
 * CriticMarkup next to its passage. Every original line keeps its number.
 *
 * CriticMarkup marks already in the document are escaped with a backslash (FR-94), so none of
 * them can open, close or pass for one of Glosa's comments; the last line counts them (FR-95).
 */
object AnnotatedCopy {
    /** `guion.md` → `guion.review.md`; a name without extension gets `.review.md` appended. */
    fun fileName(name: String): String {
        val dot = name.lastIndexOf('.')
        return if (dot > 0) name.substring(0, dot) + ".review" + name.substring(dot) else "$name.review.md"
    }

    fun build(text: String, review: ReviewFile): String {
        val index = SourceIndex(text)
        val placed = mutableListOf<Pair<IntRange, Comment>>()
        val unplaced = mutableListOf<Comment>()
        for (c in review.sorted()) {
            val r = index.range(c.anchor)
            if (r == null) unplaced += c else placed += r to c
        }

        // Overlapping ranges become one highlight followed by each of their comments.
        class Cluster(val start: Int, var end: Int, val comments: MutableList<Comment>)
        val clusters = mutableListOf<Cluster>()
        for ((range, c) in placed.sortedWith(compareBy({ it.first.first }, { it.second.timestamp }))) {
            val last = clusters.lastOrNull()
            if (last != null && range.first < last.end) {
                last.end = maxOf(last.end, range.last + 1)
                last.comments += c
            } else {
                clusters += Cluster(range.first, range.last + 1, mutableListOf(c))
            }
        }

        // Each source offset is visited once: [pos, start), then start, then (start, end).
        // An escape at a highlight's start goes before Glosa's opener, and one at its end comes
        // after Glosa's closer and comments, so the backslash stays outside the highlight (§3.5).
        val out = StringBuilder(text.length + 64 * review.comments.size)
        var escaped = 0
        var pos = 0
        for (cl in clusters) {
            escaped += appendEscaped(out, text, pos, cl.start)
            if (isEscapePoint(text, cl.start)) {
                out.append('\\')
                escaped++
            }
            out.append("{==").append(text[cl.start])
            escaped += appendEscaped(out, text, cl.start + 1, cl.end)
            out.append("==}")
            cl.comments
                .sortedWith(compareBy({ it.anchor.line }, { it.anchor.startColumn }, { it.timestamp }))
                .forEach { out.append("{>>").append(oneLine(it.text)).append("<<}") }
            pos = cl.end
        }
        escaped += appendEscaped(out, text, pos, text.length)

        if (!text.endsWith("\n")) out.append('\n')
        val count = review.comments.size
        out.append("\n<!-- Glosa review · ").append(count).append(if (count == 1) " comment" else " comments")
        out.append(" · sha256 ").append(review.documentSha256.take(12)).append(" · ").append(review.app)
        if (escaped > 0) {
            out.append(" · ").append(escaped).append(if (escaped == 1) " CriticMarkup mark" else " CriticMarkup marks")
            out.append(" from the document escaped with \\")
        }
        if (unplaced.isNotEmpty()) {
            out.append(" · not placed: ")
            out.append(unplaced.joinToString("; ") { "line ${it.anchor.line}: ${oneLine(it.text)}" }.replace("--", "- -"))
        }
        out.append(" -->\n")
        return out.toString()
    }

    /**
     * Appends `text[from, to)` with a backslash before every character at an escape point in
     * that range, and returns the number of backslashes added. Never adds a line break.
     */
    private fun appendEscaped(out: StringBuilder, text: String, from: Int, to: Int): Int {
        var added = 0
        var run = from
        for (i in from until to) {
            if (isEscapePoint(text, i)) {
                out.append(text, run, i).append('\\')
                run = i
                added++
            }
        }
        out.append(text, run, to)
        return added
    }

    /**
     * Whether a backslash goes right before `text[i]` (FR-94, §3.5): `text[i]` is the first
     * character after the `{` of an opener (`{++`, `{--`, `{~~`, `{==`, `{>>`), or the `}` of a
     * closer (`++}`, `--}`, `~~}`, `==}`, `<<}`). Each occurrence is found in the document text
     * itself, so overlapping marks are each escaped. No position can be both: an opener needs a
     * mark character at `i`, a closer needs `}`.
     */
    internal fun isEscapePoint(text: CharSequence, i: Int): Boolean {
        if (i < 0 || i >= text.length) return false
        val c = text[i]
        if (i >= 1 && text[i - 1] == '{' && i + 1 < text.length && text[i + 1] == c && c in OPENER_CHARS) return true
        return c == '}' && i >= 2 && text[i - 2] == text[i - 1] && text[i - 1] in CLOSER_CHARS
    }

    /** Every mark is a doubled character next to a brace: `{` + `cc` opens, `cc` + `}` closes. */
    private const val OPENER_CHARS = "+-~=>"
    private const val CLOSER_CHARS = "+-~=<"

    /** Line breaks inside a comment become a space, so the copy keeps the original line numbers. */
    private fun oneLine(s: String) = s.trim().replace(Regex("\\s*\\n\\s*"), " ")
}
