// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

/**
 * The annotated copy (docs/v0.1_spec.md §3.5): the document text with each comment in
 * CriticMarkup next to its passage. Every original line keeps its number.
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

        val out = StringBuilder(text.length + 64 * review.comments.size)
        var pos = 0
        for (cl in clusters) {
            out.append(text, pos, cl.start).append("{==").append(text, cl.start, cl.end).append("==}")
            cl.comments
                .sortedWith(compareBy({ it.anchor.line }, { it.anchor.startColumn }, { it.timestamp }))
                .forEach { out.append("{>>").append(oneLine(it.text)).append("<<}") }
            pos = cl.end
        }
        out.append(text, pos, text.length)

        if (!text.endsWith("\n")) out.append('\n')
        val count = review.comments.size
        out.append("\n<!-- Glosa review · ").append(count).append(if (count == 1) " comment" else " comments")
        out.append(" · sha256 ").append(review.documentSha256.take(12)).append(" · ").append(review.app)
        if (unplaced.isNotEmpty()) {
            out.append(" · not placed: ")
            out.append(unplaced.joinToString("; ") { "line ${it.anchor.line}: ${oneLine(it.text)}" }.replace("--", "- -"))
        }
        out.append(" -->\n")
        return out.toString()
    }

    /** Line breaks inside a comment become a space, so the copy keeps the original line numbers. */
    private fun oneLine(s: String) = s.trim().replace(Regex("\\s*\\n\\s*"), " ")
}
