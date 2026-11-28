// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.contextmenu.builder.item
import androidx.compose.foundation.text.contextmenu.modifier.appendTextContextMenuComponents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.fredericgil.glosa.AppViewModel
import io.github.fredericgil.glosa.R
import io.github.fredericgil.glosa.Screen
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.Comment
import io.github.fredericgil.glosa.anchoring.SourceIndex
import io.github.fredericgil.glosa.markdown.Block
import io.github.fredericgil.glosa.markdown.InlineStyle
import io.github.fredericgil.glosa.markdown.RenderedText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The selectable text currently holding a selection: block index, text index within the block, range. */
private data class ActiveSelection(val block: Int, val text: Int, val start: Int, val end: Int)

/** Where a stored comment sits in this document: its source range and the block showing it. */
private data class Located(val comment: Comment, val source: IntRange, val block: Int)

/** A tap on a link: its destination, and how to show the comments when it lies in a highlighted passage (FR-43, FR-45). */
typealias LinkHandler = (destination: String?, showComments: (() -> Unit)?) -> Unit

/** A highlighted rendered range in one text, with the comments it belongs to. */
private data class Highlight(val range: IntRange, val ids: List<String>)

private sealed interface Sheet {
    data class New(val anchor: Anchor) : Sheet
    data class Edit(val comment: Comment) : Sheet
    /** FR-17 (all comments) or FR-15 (only those on a tapped passage). */
    data class List(val only: Set<String>? = null) : Sheet
}

private object CommentMenuKey

/** How long a passage stays emphasised after jumping to it (FR-18). */
private const val EMPHASIS_MS = 1500L

/** FR-68: the deepest quote or list level that is still indented further. */
internal const val MAX_INDENT_LEVELS = 6

/** A block's kind and indentation: blocks with the same shape have the same layout around their text. */
private fun Block.shape() = Triple(javaClass, container.quoteDepth, container.listDepth)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentScreen(
    state: Screen.Document,
    model: AppViewModel,
    snackbar: SnackbarHostState,
    menu: List<MenuItem>,
    onLink: LinkHandler,
) {
    val source = state.text.text
    val blocks = state.rendered.blocks
    var active by remember(state.text) { mutableStateOf<ActiveSelection?>(null) }
    var sheet by remember(state.text) { mutableStateOf<Sheet?>(null) }
    var confirmDelete by remember { mutableStateOf<Comment?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var emphasized by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val located = remember(state.comments, state.rendered) { locate(state.comments, source, blocks) }

    LaunchedEffect(emphasized) {
        if (emphasized != null) {
            delay(EMPHASIS_MS)
            emphasized = null
        }
    }

    val activeRange = active?.let { blocks[it.block].texts[it.text].toSourceRange(it.start, it.end) }
    val activeAnchor = activeRange?.let { Anchor.fromSourceRange(source, it.first, it.last + 1) }

    fun clearSelection() {
        active = null
        focusManager.clearFocus()
    }

    fun startComment() {
        activeAnchor?.let { sheet = Sheet.New(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(model::back) },
                title = { Text(state.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                actions = {
                    // NFR-22: standard icons; the count is a badge and part of the label.
                    val count = state.comments.size
                    val countLabel = pluralStringResource(R.plurals.comment_count, count, count)
                    // NFR-26: the count sits outside the button, whose round clip cut it at large font scales; it
                    // is placed where it was on the icon's corner, and TalkBack reads the button's label only.
                    BadgedBox(
                        badge = {
                            if (count > 0) {
                                Badge(Modifier.offset(x = (-12).dp, y = 12.dp).clearAndSetSemantics {}) { Text(count.toString()) }
                            }
                        },
                    ) {
                        IconButton(onClick = { sheet = Sheet.List() }, modifier = Modifier.semantics { contentDescription = countLabel }) {
                            Icon(painterResource(R.drawable.ic_comment), contentDescription = null)
                        }
                    }
                    // FR-23: disabled while there are no comments.
                    IconButton(onClick = { exporting = true }, enabled = count > 0) {
                        Icon(painterResource(R.drawable.ic_export), contentDescription = stringResource(R.string.action_export))
                    }
                    OverflowMenu(menu)
                },
            )
        },
        bottomBar = {
            if (active != null) SelectionBar(activeAnchor, tooLong = activeRange != null && activeAnchor == null, onComment = ::startComment)
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(
                // FR-69: wider than a selection handle (about 25 dp), so a handle at a line's edge stays on screen.
                start = 28.dp,
                end = 28.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // FR-70: views are reused only for a block with the same kind and indentation, and rebuilt when
            // the indentation changes; a reused view whose indentation changed drew the selection handles
            // at the old indentation.
            itemsIndexed(blocks, contentType = { _, block -> block.shape() }) { bi, block ->
                val inBlock = located.filter { it.block == bi }
                key(block.shape()) {
                    BlockView(
                        block = block,
                        selectionFor = { ti -> active?.takeIf { it.block == bi && it.text == ti } },
                        highlightsFor = { text -> highlights(text, inBlock) },
                        emphasized = emphasized,
                        onSelectionChange = { ti, start, end ->
                            active = if (start == end) active?.takeIf { it.block != bi || it.text != ti } else ActiveSelection(bi, ti, start, end)
                        },
                        onTapHighlight = { ids -> sheet = Sheet.List(ids.toSet()) },
                        onTapLink = onLink,
                        onComment = ::startComment,
                    )
                }
            }
        }
    }

    when (val s = sheet) {
        is Sheet.New -> CommentEditor(
            quote = s.anchor.selectedText,
            initial = "",
            onCancel = { sheet = null; clearSelection() },
            onSave = { text -> model.addComment(s.anchor, text); sheet = null; clearSelection() },
        )
        is Sheet.Edit -> CommentEditor(
            quote = s.comment.anchor.selectedText,
            initial = s.comment.text,
            onCancel = { sheet = Sheet.List() },
            onSave = { text -> model.editComment(s.comment.id, text); sheet = Sheet.List() },
        )
        is Sheet.List -> CommentList(
            comments = located.filter { s.only == null || it.comment.id in s.only },
            showsAll = s.only == null,
            onDismiss = { sheet = null },
            onJump = { l ->
                sheet = null
                scope.launch {
                    listState.animateScrollToItem(l.block)
                    emphasized = l.comment.id
                }
            },
            onEdit = { sheet = Sheet.Edit(it) },
            onDelete = { confirmDelete = it },
            onDeleteAll = { confirmDeleteAll = true },
        )
        null -> Unit
    }

    confirmDelete?.let { c ->
        ConfirmDialog(
            text = stringResource(R.string.dialog_d1),
            confirm = stringResource(R.string.action_delete),
            onConfirm = { model.deleteComment(c.id); confirmDelete = null },
            onDismiss = { confirmDelete = null },
        )
    }
    if (confirmDeleteAll) {
        ConfirmDialog(
            text = pluralStringResource(R.plurals.dialog_d2, state.comments.size, state.comments.size),
            confirm = stringResource(R.string.action_delete_all_short),
            onConfirm = { model.deleteAllComments(); confirmDeleteAll = false; sheet = null },
            onDismiss = { confirmDeleteAll = false },
        )
    }
    val context = LocalContext.current
    val copied = stringResource(R.string.copied)
    val saved = stringResource(R.string.saved)
    val saveFailed = stringResource(R.string.save_failed)
    val shareTitle = stringResource(R.string.action_share)
    // FR-30: the system dialog always creates a new file, so nothing existing is overwritten.
    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/markdown")) { uri ->
        if (uri != null) scope.launch { snackbar.showSnackbar(if (model.saveAnnotatedCopy(uri)) saved else saveFailed) }
    }
    if (exporting) {
        fun shareText() = model.exportText()?.let { text ->
            val share = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            context.startActivity(Intent.createChooser(share, shareTitle))
        }
        fun copyText() = model.exportText()?.let { text ->
            context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Glosa", text))
            // Android 13+ confirms copies itself.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) scope.launch { snackbar.showSnackbar(copied) }
        }
        fun shareFile() = scope.launch {
            val uri = model.annotatedCopyUri() ?: return@launch
            val share = Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            share.clipData = ClipData.newRawUri(null, uri)
            context.startActivity(Intent.createChooser(share, shareTitle))
        }
        AlertDialog(
            onDismissRequest = { exporting = false },
            title = { Text(stringResource(R.string.export_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(pluralStringResource(R.plurals.export_body, state.comments.size, state.comments.size))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { exporting = false; copyText() }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_copy)) }
                        OutlinedButton(onClick = { exporting = false; shareText() }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_share)) }
                    }
                    Text(stringResource(R.string.export_file_body), modifier = Modifier.padding(top = 8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { exporting = false; shareFile() }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_share_file)) }
                        OutlinedButton(onClick = {
                            exporting = false
                            model.annotatedCopy()?.let { (name, _) -> saveLauncher.launch(name) }
                        }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_save_file)) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { exporting = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

private fun locate(comments: List<Comment>, source: String, blocks: List<Block>): List<Located> {
    val index = SourceIndex(source)
    return comments.mapNotNull { c ->
        val range = index.range(c.anchor) ?: return@mapNotNull null
        val block = blocks.indexOfFirst { b -> b.texts.any { it.toRenderedRange(range.first, range.last + 1) != null } }
        if (block < 0) null else Located(c, range, block)
    }.sortedWith(compareBy({ it.comment.anchor.line }, { it.comment.anchor.startColumn }, { it.comment.timestamp }))
}

private fun highlights(text: RenderedText, located: List<Located>): List<Highlight> =
    located.mapNotNull { l ->
        text.toRenderedRange(l.source.first, l.source.last + 1)?.let { Highlight(it, listOf(l.comment.id)) }
    }

@Composable
private fun SelectionBar(anchor: Anchor?, tooLong: Boolean, onComment: () -> Unit) {
    Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                tooLong -> Text(stringResource(R.string.msg_m2), style = MaterialTheme.typography.bodyMedium)
                anchor != null -> {
                    Text(lineLabel(anchor), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    Button(onClick = onComment) { Text(stringResource(R.string.action_comment)) }
                }
            }
        }
    }
}

@Composable
private fun lineLabel(anchor: Anchor): String =
    if (anchor.line == anchor.endLine) stringResource(R.string.anchor_line, anchor.line)
    else stringResource(R.string.anchor_lines, anchor.line, anchor.endLine)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentEditor(quote: String, initial: String, onCancel: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    val scale = LocalTextScale.current
    ModalBottomSheet(onDismissRequest = onCancel, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().padding(horizontal = 24.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(quote.replace('\n', ' '), maxLines = 3, overflow = TextOverflow.Ellipsis, fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium.scaledBy(scale))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.comment_hint)) },
                textStyle = MaterialTheme.typography.bodyLarge.scaledBy(scale),
                // Start each sentence with a capital letter (PO request, 2026-11-18).
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                minLines = 3,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
                Spacer(Modifier.width(8.dp))
                // FR-14, FR-19: nothing is saved while the text is empty.
                Button(onClick = { onSave(text.trim()) }, enabled = text.isNotBlank()) { Text(stringResource(R.string.action_save)) }
            }
            Spacer(Modifier.navigationBarsPadding())
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentList(
    comments: List<Located>,
    showsAll: Boolean,
    onDismiss: () -> Unit,
    onJump: (Located) -> Unit,
    onEdit: (Comment) -> Unit,
    onDelete: (Comment) -> Unit,
    onDeleteAll: () -> Unit,
) {
    val scale = LocalTextScale.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        // FR-52: the title says whether the list shows all comments or one passage's, with the count.
        // FR-53: "Delete all comments" sits in its menu, only in the full list and while there are comments.
        Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(if (showsAll) R.string.comments_title else R.string.comments_title_passage, comments.size),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp).semantics { heading() },
            )
            if (showsAll && comments.isNotEmpty()) {
                OverflowMenu(listOf(MenuItem(stringResource(R.string.action_delete_all), onDeleteAll)))
            }
        }
        if (comments.isEmpty()) {
            Text(
                stringResource(R.string.list_empty),
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp).navigationBarsPadding(),
                style = MaterialTheme.typography.bodyLarge.scaledBy(scale),
            )
            return@ModalBottomSheet
        }
        HorizontalDivider()
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            items(comments, key = { it.comment.id }) { l ->
                val c = l.comment
                Column(Modifier.fillMaxWidth().clickable { onJump(l) }.padding(start = 24.dp, end = 8.dp, top = 12.dp)) {
                    Text(lineLabel(c.anchor), style = MaterialTheme.typography.labelMedium.scaledBy(scale), color = MaterialTheme.colorScheme.primary)
                    Text(
                        c.anchor.selectedText.replace('\n', ' ').take(80),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium.scaledBy(scale),
                    )
                    Text(c.text, style = MaterialTheme.typography.bodyLarge.scaledBy(scale), modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { onEdit(c) }) { Text(stringResource(R.string.action_edit)) }
                        TextButton(onClick = { onDelete(c) }) { Text(stringResource(R.string.action_delete)) }
                    }
                }
                HorizontalDivider()
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

@Composable
private fun ConfirmDialog(text: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

// --- Blocks ---

@Composable
private fun BlockView(
    block: Block,
    selectionFor: (Int) -> ActiveSelection?,
    highlightsFor: (RenderedText) -> List<Highlight>,
    emphasized: String?,
    onSelectionChange: (text: Int, start: Int, end: Int) -> Unit,
    onTapHighlight: (List<String>) -> Unit,
    onTapLink: LinkHandler,
    onComment: () -> Unit,
) {
    val c = block.container
    val scale = LocalTextScale.current
    val quoteColor = MaterialTheme.colorScheme.outlineVariant
    // FR-68: at most 6 levels of indentation each for quotes and lists, so text never runs out of width.
    val quoteDepth = minOf(c.quoteDepth, MAX_INDENT_LEVELS)
    val listDepth = minOf(c.listDepth, MAX_INDENT_LEVELS)
    val quoteModifier = if (quoteDepth == 0) Modifier else Modifier
        .drawBehind {
            for (q in 0 until quoteDepth) {
                drawRect(quoteColor, topLeft = Offset(q * 12.dp.toPx(), 0f), size = Size(3.dp.toPx(), size.height))
            }
        }
        .padding(start = (quoteDepth * 12).dp + 4.dp)

    Row(quoteModifier.padding(start = (maxOf(listDepth - 1, 0) * 20).dp)) {
        if (c.listDepth > 0) {
            Box(Modifier.width(24.dp)) {
                // Generated glyphs are not part of the selectable text (docs/v0.1_spec.md §3.2 rule 1).
                c.marker?.let { Text(it, style = MaterialTheme.typography.bodyLarge.scaledBy(scale)) }
            }
        }
        Box(Modifier.weight(1f)) {
            val typography = MaterialTheme.typography

            @Composable
            fun field(index: Int, text: RenderedText, style: TextStyle) = SelectableText(
                text = text,
                style = style.scaledBy(scale),
                highlights = highlightsFor(text),
                emphasized = emphasized,
                selection = selectionFor(index),
                onSelectionChange = { s, e -> onSelectionChange(index, s, e) },
                onTapHighlight = onTapHighlight,
                onTapLink = onTapLink,
                onComment = onComment,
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
                is Block.Code -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // FR-28: front matter gets a label; the block stays commentable.
                    if (block.frontMatter) {
                        Text(
                            stringResource(R.string.front_matter),
                            style = typography.labelMedium.scaledBy(scale),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    val codeBackground = MaterialTheme.colorScheme.surfaceVariant
                    Surface(color = codeBackground, shape = MaterialTheme.shapes.small) {
                        // FR-08: wide code scrolls horizontally, with a fade where more is hidden.
                        val scroll = rememberScrollState()
                        Box(Modifier.edgeFade(scroll, codeBackground).horizontalScroll(scroll).padding(12.dp)) {
                            field(0, block.text, typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
                        }
                    }
                }
                is Block.ThematicBreak -> HorizontalDivider(Modifier.padding(vertical = 8.dp))
                is Block.Table -> TableView(block) { index, text, header ->
                    field(index, text, typography.bodyMedium.copy(fontWeight = if (header) FontWeight.SemiBold else null))
                }
            }
        }
    }
}

@Composable
private fun TableView(table: Block.Table, cell: @Composable (index: Int, text: RenderedText, header: Boolean) -> Unit) {
    val columns = table.header.size
    val rows = listOf(table.header) + table.rows
    // Column widths follow the system font scale (FR-10) and the in-app text size (FR-33),
    // so short cells do not wrap mid-word.
    val fontScale = LocalDensity.current.fontScale
    val textScale = LocalTextScale.current
    val widths = (0 until columns).map { col ->
        val longest = rows.maxOf { row -> row.getOrNull(col)?.text?.length ?: 0 }
        tableColumnWidth(longest, fontScale, textScale).dp
    }
    val border = MaterialTheme.colorScheme.outlineVariant
    // FR-08: wide tables scroll horizontally, with a fade where more is hidden.
    val scroll = rememberScrollState()
    Column(Modifier.edgeFade(scroll, MaterialTheme.colorScheme.background).horizontalScroll(scroll)) {
        var index = 0
        rows.forEachIndexed { r, row ->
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
 * One read-only text field per selectable text (decisions.md 2026-11-18 — Selection approach):
 * it exposes the exact selected range. Styles come in through a visual transformation with
 * identity offsets, so the range is the rendered range.
 */
@Composable
private fun SelectableText(
    text: RenderedText,
    style: TextStyle,
    highlights: List<Highlight>,
    emphasized: String?,
    selection: ActiveSelection?,
    onSelectionChange: (Int, Int) -> Unit,
    onTapHighlight: (List<String>) -> Unit,
    onTapLink: LinkHandler,
    onComment: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val annotated = remember(text, highlights, emphasized, colors, dark) {
        annotate(text, highlights, emphasized, colors.primary, colors.surfaceVariant, dark)
    }
    val transformation = remember(annotated) { VisualTransformation { TransformedText(annotated, OffsetMapping.Identity) } }
    val range = if (selection != null) TextRange(selection.start, selection.end) else TextRange.Zero
    val label = stringResource(R.string.action_comment)

    BasicTextField(
        value = TextFieldValue(text.text, range),
        onValueChange = { v ->
            if (v.selection == range) return@BasicTextField
            onSelectionChange(v.selection.min, v.selection.max)
            if (v.selection.collapsed) {
                val at = v.selection.start
                val hit = highlights.filter { at >= it.range.first && at <= it.range.last + 1 }.flatMap { it.ids }
                // FR-43, FR-45: a tap on a link is a link tap, inside a highlighted passage too, and the
                // passage's comments stay one tap away.
                val link = text.styles.firstOrNull { it.style == InlineStyle.LINK && at >= it.start && at <= it.end }
                if (link != null) {
                    onTapLink(link.destination, if (hit.isNotEmpty()) ({ onTapHighlight(hit) }) else null)
                    return@BasicTextField
                }
                // FR-15: a tap elsewhere in a highlighted passage shows its comments.
                if (hit.isNotEmpty()) onTapHighlight(hit)
            }
        },
        readOnly = true,
        textStyle = style.copy(color = colors.onBackground),
        visualTransformation = transformation,
        cursorBrush = SolidColor(Color.Transparent),
        modifier = Modifier.appendTextContextMenuComponents {
            // FR-12: "Comment" in the selection menu.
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
    highlights: List<Highlight>,
    emphasized: String?,
    link: Color,
    codeBackground: Color,
    dark: Boolean,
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
    for (h in highlights) {
        val strong = emphasized != null && emphasized in h.ids
        val color = when {
            strong && dark -> HighlightEmphasisDark
            strong -> HighlightEmphasisLight
            dark -> HighlightDark
            else -> HighlightLight
        }
        addStyle(SpanStyle(background = color), h.range.first, h.range.last + 1)
    }
}
