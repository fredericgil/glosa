// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.contextmenu.builder.item
import androidx.compose.foundation.text.contextmenu.modifier.appendTextContextMenuComponents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.os.SystemClock
import io.github.fredericgil.glosa.R
import io.github.fredericgil.glosa.Screen
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.markdown.Block
import io.github.fredericgil.glosa.markdown.InlineStyle
import io.github.fredericgil.glosa.markdown.RenderedText

/** The selectable text currently holding a selection: block index, text index within the block, range. */
private data class ActiveSelection(val block: Int, val text: Int, val start: Int, val end: Int)

/** Spike: comments live in memory only. */
private data class DraftComment(val anchor: Anchor, val sourceStart: Int, val sourceEnd: Int, val text: String)

private object CommentMenuKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentScreen(state: Screen.Document, onBack: () -> Unit) {
    var active by remember(state) { mutableStateOf<ActiveSelection?>(null) }
    val comments = remember(state) { mutableStateListOf<DraftComment>() }
    var editing by remember(state) { mutableStateOf<Pair<Anchor, IntRange>?>(null) }
    var renderMs by remember(state) { mutableLongStateOf(-1L) }
    val focusManager = LocalFocusManager.current

    // NFR-08: time from intent / pick to the first frame with the document composed.
    LaunchedEffect(state) {
        withFrameNanos { }
        renderMs = SystemClock.elapsedRealtime() - state.startedAtMs
    }

    val source = state.text.text
    val blocks = state.rendered.blocks

    fun selectedRange(sel: ActiveSelection): IntRange? =
        blocks[sel.block].texts[sel.text].toSourceRange(sel.start, sel.end)

    val activeRange = active?.let(::selectedRange)
    val activeAnchor = activeRange?.let { Anchor.fromSourceRange(source, it.first, it.last + 1) }

    fun startComment() {
        val range = activeRange ?: return
        val anchor = activeAnchor ?: return
        editing = anchor to range
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            pluralStringResource(R.plurals.comment_count, comments.size, comments.size) +
                                if (renderMs >= 0) " · " + stringResource(R.string.spike_rendered_in, renderMs) else "",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                },
            )
        },
        bottomBar = {
            if (active != null) {
                SelectionPanel(activeAnchor, tooLong = activeRange != null && activeAnchor == null, onComment = ::startComment)
            }
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(blocks) { bi, block ->
                BlockView(
                    block = block,
                    selectionFor = { ti -> active?.takeIf { it.block == bi && it.text == ti } },
                    highlightsFor = { text -> highlights(text, comments) },
                    onSelectionChange = { ti, start, end ->
                        active = if (start == end) {
                            active?.takeIf { it.block != bi || it.text != ti }
                        } else {
                            ActiveSelection(bi, ti, start, end)
                        }
                    },
                    onComment = ::startComment,
                )
            }
        }
    }

    editing?.let { (anchor, range) ->
        CommentDialog(
            quote = anchor.selectedText,
            onCancel = {
                editing = null
                active = null
                focusManager.clearFocus()
            },
            onSave = { text ->
                comments += DraftComment(anchor, range.first, range.last + 1, text)
                editing = null
                active = null
                focusManager.clearFocus()
            },
        )
    }
}

private fun highlights(text: RenderedText, comments: List<DraftComment>): List<IntRange> =
    comments.mapNotNull { text.toRenderedRange(it.sourceStart, it.sourceEnd) }

@Composable
private fun SelectionPanel(anchor: Anchor?, tooLong: Boolean, onComment: () -> Unit) {
    Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when {
                tooLong -> Text(stringResource(R.string.msg_m2), style = MaterialTheme.typography.bodyMedium)
                anchor != null -> {
                    Text(
                        if (anchor.line == anchor.endLine) {
                            stringResource(R.string.spike_anchor_one_line, anchor.line, anchor.startColumn, anchor.endColumn)
                        } else {
                            stringResource(R.string.spike_anchor_lines, anchor.line, anchor.endLine, anchor.startColumn, anchor.endColumn)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        anchor.selectedText.replace("\n", "⏎\n"),
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Button(onClick = onComment) { Text(stringResource(R.string.action_comment)) }
                }
            }
        }
    }
}

@Composable
private fun CommentDialog(quote: String, onCancel: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.action_comment)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(quote, maxLines = 3, overflow = TextOverflow.Ellipsis, fontStyle = FontStyle.Italic)
                OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(stringResource(R.string.comment_hint)) })
            }
        },
        confirmButton = { TextButton(onClick = { onSave(text.trim()) }, enabled = text.isNotBlank()) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) } },
    )
}

// --- Blocks ---

@Composable
private fun BlockView(
    block: Block,
    selectionFor: (Int) -> ActiveSelection?,
    highlightsFor: (RenderedText) -> List<IntRange>,
    onSelectionChange: (text: Int, start: Int, end: Int) -> Unit,
    onComment: () -> Unit,
) {
    val c = block.container
    val quoteColor = MaterialTheme.colorScheme.outlineVariant
    val quoteModifier = if (c.quoteDepth == 0) Modifier else Modifier
        .drawBehind {
            for (q in 0 until c.quoteDepth) {
                drawRect(quoteColor, topLeft = Offset(q * 12.dp.toPx(), 0f), size = Size(3.dp.toPx(), size.height))
            }
        }
        .padding(start = (c.quoteDepth * 12).dp + 4.dp)

    Row(quoteModifier.padding(start = (maxOf(c.listDepth - 1, 0) * 20).dp)) {
        if (c.listDepth > 0) {
            Box(Modifier.width(24.dp)) {
                // Generated glyphs are not part of the selectable text (docs/v0.1_spec.md §3.2 rule 1).
                c.marker?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
            }
        }
        Box(Modifier.weight(1f)) {
            BlockContent(block, selectionFor, highlightsFor, onSelectionChange, onComment)
        }
    }
}

@Composable
private fun BlockContent(
    block: Block,
    selectionFor: (Int) -> ActiveSelection?,
    highlightsFor: (RenderedText) -> List<IntRange>,
    onSelectionChange: (Int, Int, Int) -> Unit,
    onComment: () -> Unit,
) {
    val typography = MaterialTheme.typography
    @Composable
    fun field(index: Int, text: RenderedText, style: TextStyle, modifier: Modifier = Modifier) = SelectableText(
        text = text,
        style = style,
        highlights = highlightsFor(text),
        selection = selectionFor(index),
        onSelectionChange = { s, e -> onSelectionChange(index, s, e) },
        onComment = onComment,
        modifier = modifier,
    )

    when (block) {
        is Block.Paragraph -> field(0, block.text, typography.bodyLarge)
        is Block.Heading -> field(
            0,
            block.text,
            when (block.level) {
                1 -> typography.headlineMedium
                2 -> typography.headlineSmall
                3 -> typography.titleLarge
                else -> typography.titleMedium
            }.copy(fontWeight = FontWeight.SemiBold),
        )
        is Block.Code -> Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
            Box(Modifier.horizontalScroll(rememberScrollState()).padding(12.dp)) {
                field(0, block.text, typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
            }
        }
        is Block.ThematicBreak -> HorizontalDivider(Modifier.padding(vertical = 8.dp))
        is Block.Table -> TableView(block) { index, text, header ->
            field(index, text, typography.bodyMedium.copy(fontWeight = if (header) FontWeight.SemiBold else null))
        }
    }
}

@Composable
private fun TableView(table: Block.Table, cell: @Composable (index: Int, text: RenderedText, header: Boolean) -> Unit) {
    val columns = table.header.size
    val widths = (0 until columns).map { col ->
        val longest = (listOf(table.header) + table.rows).maxOf { row -> row.getOrNull(col)?.text?.length ?: 0 }
        (longest * 9 + 24).coerceIn(72, 260).dp
    }
    val border = MaterialTheme.colorScheme.outlineVariant
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        var index = 0
        (listOf(table.header) + table.rows).forEachIndexed { r, row ->
            Row {
                for (col in 0 until columns) {
                    val text = row.getOrNull(col)
                    Box(Modifier.width(widths[col]).padding(horizontal = 8.dp, vertical = 6.dp)) {
                        if (text != null) cell(index, text, r == 0)
                    }
                    if (text != null) index++
                }
            }
            HorizontalDivider(Modifier.width(widths.fold(0.dp) { a, w -> a + w }), color = border)
        }
    }
}

/**
 * Selection approach under test in the spike (docs/v0.1_spec.md §6, candidate 2): a read-only
 * text field per selectable text, which exposes the exact selected range. Styles come in through
 * a visual transformation with identity offsets, so the range is the rendered range.
 */
@Composable
private fun SelectableText(
    text: RenderedText,
    style: TextStyle,
    highlights: List<IntRange>,
    selection: ActiveSelection?,
    onSelectionChange: (Int, Int) -> Unit,
    onComment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val highlight = if (isSystemInDarkTheme()) HighlightDark else HighlightLight
    val annotated = remember(text, highlights, colors) { annotate(text, highlights, colors.primary, colors.surfaceVariant, highlight) }
    val transformation = remember(annotated) { VisualTransformation { TransformedText(annotated, OffsetMapping.Identity) } }
    val range = if (selection != null) androidx.compose.ui.text.TextRange(selection.start, selection.end) else androidx.compose.ui.text.TextRange.Zero
    val label = stringResource(R.string.action_comment)

    BasicTextField(
        value = TextFieldValue(text.text, range),
        onValueChange = { v ->
            if (v.selection != range) onSelectionChange(v.selection.min, v.selection.max)
        },
        readOnly = true,
        textStyle = style.copy(color = colors.onBackground),
        visualTransformation = transformation,
        cursorBrush = SolidColor(Color.Transparent),
        modifier = modifier.appendTextContextMenuComponents {
            if (selection != null) {
                separator()
                item(CommentMenuKey, label) {
                    onComment()
                    close()
                }
                separator()
            }
        },
    )
}

private fun annotate(
    text: RenderedText,
    highlights: List<IntRange>,
    link: Color,
    codeBackground: Color,
    highlight: Color,
): AnnotatedString = buildAnnotatedString {
    append(text.text)
    for (s in text.styles) {
        val span = when (s.style) {
            InlineStyle.STRONG -> SpanStyle(fontWeight = FontWeight.Bold)
            InlineStyle.EMPHASIS -> SpanStyle(fontStyle = FontStyle.Italic)
            InlineStyle.CODE -> SpanStyle(fontFamily = FontFamily.Monospace, background = codeBackground)
            InlineStyle.STRIKETHROUGH -> SpanStyle(textDecoration = TextDecoration.LineThrough)
            InlineStyle.LINK -> SpanStyle(color = link, textDecoration = TextDecoration.Underline)
            InlineStyle.IMAGE_ALT -> SpanStyle(fontStyle = FontStyle.Italic)
        }
        addStyle(span, s.start, s.end)
    }
    for (h in highlights) addStyle(SpanStyle(background = highlight), h.first, h.last + 1)
}
