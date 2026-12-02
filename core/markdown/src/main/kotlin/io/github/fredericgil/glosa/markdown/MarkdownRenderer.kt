// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import org.commonmark.ext.autolink.AutolinkExtension
import org.commonmark.ext.front.matter.YamlFrontMatterBlock
import org.commonmark.ext.front.matter.YamlFrontMatterExtension
import org.commonmark.ext.gfm.strikethrough.Strikethrough
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension
import org.commonmark.ext.gfm.tables.TableBlock
import org.commonmark.ext.gfm.tables.TableCell
import org.commonmark.ext.gfm.tables.TableHead
import org.commonmark.ext.gfm.tables.TableRow
import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.ext.task.list.items.TaskListItemMarker
import org.commonmark.ext.task.list.items.TaskListItemsExtension
import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.HtmlBlock
import org.commonmark.node.HtmlInline
import org.commonmark.node.Image
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.Link
import org.commonmark.node.LinkReferenceDefinition
import org.commonmark.node.ListItem
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.IncludeSourceSpans
import org.commonmark.parser.Parser

/**
 * Turns LF-normalised Markdown source into a [MarkdownDocument]: blocks of rendered text, each
 * with a map back to source positions (docs/v0.1_spec.md §3.2, §6).
 */
object MarkdownRenderer {
    private val parser: Parser = Parser.builder()
        .extensions(
            listOf(
                YamlFrontMatterExtension.create(),
                TablesExtension.create(),
                StrikethroughExtension.create(),
                TaskListItemsExtension.create(),
                AutolinkExtension.create(),
            ),
        )
        .includeSourceSpans(IncludeSourceSpans.BLOCKS_AND_INLINES)
        .build()

    fun render(source: String): MarkdownDocument {
        val root = parser.parse(source)
        val out = mutableListOf<Block>()
        Walker(source, out).blocks(root, quoteDepth = 0, listDepth = 0)
        return MarkdownDocument(source, out)
    }

    private class Walker(private val src: String, private val out: MutableList<Block>) {
        private val lineStarts: IntArray = buildList {
            add(0)
            src.forEachIndexed { i, c -> if (c == '\n') add(i + 1) }
        }.toIntArray()

        private var pendingMarker: String? = null

        private fun lineStart(line: Int) = lineStarts[line]
        private fun lineEnd(line: Int) = if (line + 1 < lineStarts.size) lineStarts[line + 1] - 1 else src.length

        private fun container(q: Int, l: Int) = Container(q, l, pendingMarker).also { pendingMarker = null }

        private fun segments(n: Node): List<IntRange> = n.sourceSpans.map {
            val s = lineStart(it.lineIndex) + it.columnIndex
            s until s + it.length
        }

        fun blocks(parent: Node, quoteDepth: Int, listDepth: Int) {
            var n = parent.firstChild
            while (n != null) {
                if (n is LinkReferenceDefinition) {
                    // FR-108: a run of definitions is drawn as written, as one block.
                    val run = mutableListOf<Node>()
                    while (n is LinkReferenceDefinition) {
                        run += n
                        n = n.next
                    }
                    definitions(run)?.let { out += Block.Code(container(quoteDepth, listDepth), "", it) }
                    continue
                }
                block(n, quoteDepth, listDepth)
                n = n.next
            }
        }

        private fun block(n: Node, q: Int, l: Int) {
            when (n) {
                is Paragraph -> {
                    (n.firstChild as? TaskListItemMarker)?.let { pendingMarker = taskMarker(it) }
                    out += Block.Paragraph(container(q, l), inlineText(n))
                }
                is Heading -> out += Block.Heading(container(q, l), n.level, inlineText(n))
                is FencedCodeBlock -> out += Block.Code(
                    container(q, l),
                    n.info.orEmpty(),
                    codeText(n.literal, firstLine(n) + 1),
                    label = fenceLabel(n),
                )
                is IndentedCodeBlock -> out += Block.Code(container(q, l), "", codeText(n.literal, firstLine(n)))
                is HtmlBlock -> out += Block.Code(container(q, l), "html", codeText(n.literal, firstLine(n)))
                is YamlFrontMatterBlock -> out += Block.Code(container(q, l), "yaml", rawLines(n), frontMatter = true)
                is ThematicBreak -> out += Block.ThematicBreak(container(q, l))
                is BlockQuote -> blocks(n, q + 1, l)
                is BulletList -> items(n, q, l + 1) { bullet(l + 1) }
                is OrderedList -> {
                    var number = n.markerStartNumber ?: 1
                    val delimiter = n.markerDelimiter ?: "."
                    items(n, q, l + 1) { "${number++}$delimiter" }
                }
                is TableBlock -> out += table(n, q, l)
                is TaskListItemMarker -> pendingMarker = taskMarker(n)
                else -> if (n.sourceSpans.isNotEmpty()) out += Block.Code(container(q, l), "", rawLines(n))
            }
        }

        private inline fun items(list: Node, q: Int, l: Int, marker: () -> String) {
            var item = list.firstChild
            while (item != null) {
                if (item is ListItem) {
                    pendingMarker = marker()
                    blocks(item, q, l)
                    pendingMarker = null
                }
                item = item.next
            }
        }

        private fun bullet(depth: Int) = when (depth) { 1 -> "•"; 2 -> "◦"; else -> "▪" }
        private fun taskMarker(m: TaskListItemMarker) = if (m.isChecked) "☑" else "☐"

        private fun firstLine(n: Node) = n.sourceSpans.firstOrNull()?.lineIndex ?: 0

        private fun table(t: TableBlock, q: Int, l: Int): Block.Table {
            val header = mutableListOf<RenderedText>()
            val rows = mutableListOf<List<RenderedText>>()
            val alignments = mutableListOf<Block.Alignment>()
            var section = t.firstChild
            while (section != null) {
                var row = section.firstChild
                while (row != null) {
                    if (row is TableRow) {
                        val cells = mutableListOf<RenderedText>()
                        var cell = row.firstChild
                        while (cell != null) {
                            if (cell is TableCell) {
                                cells += inlineText(cell)
                                if (section is TableHead) alignments += alignment(cell)
                            }
                            cell = cell.next
                        }
                        if (section is TableHead) header += cells else rows += cells + extraCells(row, header.size)
                    }
                    row = row.next
                }
                section = section.next
            }
            return Block.Table(container(q, l), header, rows, alignments, sourceLine = firstLine(t))
        }

        /**
         * FR-110: GFM ignores a body row's cells beyond the header's count, but they stay in the
         * source, so a selection across rows would quote text the reviewer never saw (§3.4). They are
         * drawn as written, after the row's other cells, split as the parser splits a row: on pipes
         * that no backslash escapes, each trimmed, without the row's first and last pipe. Empty cells
         * at the end are left out.
         */
        private fun extraCells(row: TableRow, columns: Int): List<RenderedText> {
            val line = segments(row).firstOrNull() ?: return emptyList()
            val cells = rowCells(line)
            if (cells.size <= columns) return emptyList()
            return cells.drop(columns).dropLastWhile { it.isEmpty() }.map { cell ->
                val b = TextBuilder(src)
                for (k in cell) b.append(src[k], k, k + 1)
                b.build()
            }
        }

        /** The source range of each cell of a table row's [line], trimmed (empty for an empty cell). */
        private fun rowCells(line: IntRange): List<IntRange> {
            fun blank(c: Char) = c == ' ' || c == '\t'
            var i = line.first
            var end = line.last + 1
            while (i < end && blank(src[i])) i++
            while (end > i && blank(src[end - 1])) end--
            if (i < end && src[i] == '|') i++
            val cells = mutableListOf<IntRange>()
            var start = i
            fun close(e: Int) {
                var s = start
                var t = e
                while (s < t && blank(src[s])) s++
                while (t > s && blank(src[t - 1])) t--
                cells += s until t
            }
            while (i < end) {
                when {
                    src[i] == '\\' && i + 1 < end && src[i + 1] == '|' -> i += 2
                    src[i] == '|' -> { close(i); i++; start = i }
                    else -> i++
                }
            }
            if (start < end) close(end)
            return cells
        }

        private fun alignment(c: TableCell) = when (c.alignment) {
            TableCell.Alignment.LEFT -> Block.Alignment.LEFT
            TableCell.Alignment.CENTER -> Block.Alignment.CENTER
            TableCell.Alignment.RIGHT -> Block.Alignment.RIGHT
            else -> Block.Alignment.NONE
        }

        // --- Inline content ---

        private fun inlineText(parent: Node): RenderedText {
            val b = TextBuilder(src)
            inlines(parent, b)
            return b.build()
        }

        private fun inlines(parent: Node, b: TextBuilder) {
            var n = parent.firstChild
            while (n != null) {
                inline(n, b)
                n = n.next
            }
        }

        private fun inline(n: Node, b: TextBuilder) {
            when (n) {
                is Text -> b.appendAligned(n.literal, segments(n))
                is HtmlInline -> b.appendAligned(n.literal, segments(n))
                is Code -> {
                    val start = b.length
                    b.appendAligned(n.literal, codeContent(segments(n)))
                    b.style(start, b.length, InlineStyle.CODE)
                }
                is Emphasis -> styled(n, b, InlineStyle.EMPHASIS)
                is StrongEmphasis -> styled(n, b, InlineStyle.STRONG)
                is Strikethrough -> styled(n, b, InlineStyle.STRIKETHROUGH)
                is Link -> styled(n, b, InlineStyle.LINK, n.destination)
                is Image -> styled(n, b, InlineStyle.IMAGE_ALT)
                is SoftLineBreak -> {
                    val nl = newlineAfter(b.lastSourceEnd)
                    b.append(' ', nl, nl + 1)
                }
                is HardLineBreak -> {
                    val nl = newlineAfter(b.lastSourceEnd)
                    b.append('\n', maxOf(b.lastSourceEnd, 0), nl + 1)
                }
                is TaskListItemMarker -> Unit
                else -> inlines(n, b)
            }
        }

        private fun styled(n: Node, b: TextBuilder, style: InlineStyle, destination: String? = null) {
            val start = b.length
            inlines(n, b)
            b.style(start, b.length, style, destination)
        }

        private fun newlineAfter(from: Int): Int {
            val nl = src.indexOf('\n', maxOf(from, 0))
            return if (nl < 0) maxOf(src.length - 1, 0) else nl
        }

        /** Source segments of a code span without its backtick runs and the one stripped space. */
        private fun codeContent(segs: List<IntRange>): List<IntRange> {
            if (segs.isEmpty()) return segs
            val first = segs.first()
            var ticks = 0
            while (first.first + ticks <= first.last && src[first.first + ticks] == '`') ticks++
            val inner = segs.toMutableList()
            inner[0] = (first.first + ticks)..inner[0].last
            inner[inner.size - 1] = inner.last().first..(inner.last().last - ticks)
            if (inner.size == 1) {
                val r = inner[0]
                val content = if (r.isEmpty()) "" else src.substring(r.first, r.last + 1)
                if (content.length >= 2 && content.first() == ' ' && content.last() == ' ' && content.isNotBlank()) {
                    inner[0] = (r.first + 1)..(r.last - 1)
                }
            }
            return inner
        }

        // --- Literal blocks ---

        /**
         * Code-like literal whose line i sits on source line [firstContentLine] + i, after a
         * prefix (container markers, indentation) that the parser removed.
         */
        private fun codeText(literal: String, firstContentLine: Int): RenderedText {
            val b = TextBuilder(src)
            val lines = literal.removeSuffix("\n").split('\n')
            for ((i, line) in lines.withIndex()) {
                val srcLine = firstContentLine + i
                if (srcLine >= lineStarts.size) {
                    b.appendAligned(line, emptyList())
                } else {
                    val ls = lineStart(srcLine)
                    val le = lineEnd(srcLine)
                    val offset = (le - ls) - line.length
                    if (offset >= 0 && src.regionMatches(ls + offset, line, 0, line.length)) {
                        line.forEachIndexed { k, c -> b.append(c, ls + offset + k, ls + offset + k + 1) }
                    } else {
                        b.appendAligned(line, listOf(ls until le))
                    }
                    if (i < lines.lastIndex) b.append('\n', le, le + 1)
                }
            }
            return b.build()
        }

        /**
         * FR-108: the definitions' source lines without the container markers the parser removed,
         * one per line; null if the parser gave them no positions.
         */
        private fun definitions(run: List<Node>): RenderedText? {
            val spans = run.flatMap(::segments)
            if (spans.isEmpty()) return null
            val b = TextBuilder(src)
            for ((k, span) in spans.withIndex()) {
                if (k > 0) {
                    val nl = newlineAfter(spans[k - 1].last + 1)
                    b.append('\n', nl, nl + 1)
                }
                for (i in span) b.append(src[i], i, i + 1)
            }
            return b.build()
        }

        /**
         * FR-109: the info string of [n]'s opening fence as written (entities and escapes not
         * decoded, unlike the parser's `info`), without the fence and the spaces around it; null
         * if there is none.
         */
        private fun fenceLabel(n: FencedCodeBlock): RenderedText? {
            val line = segments(n).firstOrNull() ?: return null
            var i = line.first
            val end = line.last + 1
            while (i < end && (src[i] == ' ' || src[i] == '\t')) i++
            val fence = if (i < end) src[i] else return null
            while (i < end && src[i] == fence) i++
            while (i < end && (src[i] == ' ' || src[i] == '\t')) i++
            var e = end
            while (e > i && (src[e - 1] == ' ' || src[e - 1] == '\t')) e--
            if (i >= e) return null
            val b = TextBuilder(src)
            for (k in i until e) b.append(src[k], k, k + 1)
            return b.build()
        }

        /** The source lines a block covers, as they are. */
        private fun rawLines(n: Node): RenderedText {
            val first = n.sourceSpans.first().lineIndex
            val last = n.sourceSpans.last().lineIndex
            val s = lineStart(first)
            val e = lineEnd(last)
            val b = TextBuilder(src)
            for (i in s until e) b.append(src[i], i, i + 1)
            return b.build()
        }
    }
}
