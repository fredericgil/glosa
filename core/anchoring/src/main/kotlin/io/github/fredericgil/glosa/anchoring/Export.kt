// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.anchoring

/**
 * The export text for the AI agent (docs/v0.1_spec.md §3.4). Labels are always English, whatever the
 * UI language, so every agent session reads the same structure.
 */
object Export {
    fun build(review: ReviewFile): String = buildString {
        val comments = review.sorted()
        append("# Review comments: ").append(review.document).append("\n\n")
        append("sha256: ").append(review.documentSha256.take(12))
        append(" · ").append(comments.size).append(if (comments.size == 1) " comment" else " comments")
        append(" · ").append(review.app).append("\n")
        comments.forEachIndexed { i, c ->
            val a = c.anchor
            append("\n## ").append(i + 1).append(" — ")
            if (a.line == a.endLine) append("line ").append(a.line) else append("lines ").append(a.line).append('–').append(a.endLine)
            append("\n\n")
            a.selectedText.split('\n').forEach { line ->
                append(if (line.isEmpty()) ">" else "> $line").append('\n')
            }
            append('\n').append(c.text).append('\n')
        }
    }
}
