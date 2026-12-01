// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.contextmenu.builder.item
import androidx.compose.foundation.text.contextmenu.data.TextContextMenuKeys
import androidx.compose.foundation.text.contextmenu.modifier.appendTextContextMenuComponents
import androidx.compose.foundation.text.contextmenu.modifier.filterTextContextMenuComponents
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.selection.SelectionState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.fredericgil.glosa.AppViewModel
import io.github.fredericgil.glosa.R
import io.github.fredericgil.glosa.Screen
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.Comment
import io.github.fredericgil.glosa.anchoring.SelectionSummary
import io.github.fredericgil.glosa.anchoring.SourceIndex
import io.github.fredericgil.glosa.markdown.Block
import io.github.fredericgil.glosa.markdown.InlineStyle
import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.RenderedText
import io.github.fredericgil.glosa.markdown.TextRef
import io.github.fredericgil.glosa.markdown.sourceRange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Where a stored comment sits in this document: its source range and the block showing it. */
private data class Located(val comment: Comment, val source: IntRange, val block: Int)

/** A tap on a link: its destination, and how to show the comments when it lies in a highlighted passage (FR-43, FR-45). */
typealias LinkHandler = (destination: String?, showComments: (() -> Unit)?) -> Unit

/** A highlighted rendered range in one text, with the comments it belongs to. */
private data class Highlight(val range: IntRange, val ids: List<String>)

/** What the selection bar and Comment act on: the selection's source range and the bar's data (FR-84, FR-85). */
private data class SourceSelection(val range: IntRange, val summary: SelectionSummary)

private sealed interface Sheet {
    data class New(val anchor: Anchor) : Sheet
    data class Edit(val comment: Comment) : Sheet
    /** FR-17 (all comments) or FR-15 (only those on a tapped passage). */
    data class List(val only: Set<String>? = null) : Sheet
}

private object CommentMenuKey

/** How long a passage stays emphasised after jumping to it (FR-107). */
private const val EMPHASIS_MS = 1500L

/** FR-68: the deepest quote or list level that is still indented further. */
internal const val MAX_INDENT_LEVELS = 6

/** FR-69: wider than a selection handle (about 25 dp), so a handle at a line's start or end is drawn whole. */
private val SIDE_MARGIN = 28.dp

/** FR-89: dragging a handle this close to the top or the bottom of the document area scrolls it. */
private val EDGE_SCROLL = 48.dp

/** The document area (the selection container), found by the instrumented tests. */
const val DOCUMENT_TAG = "glosa-document"

/** A block's kind and indentation: blocks with the same shape have the same layout around their text. */
private fun Block.shape() = Triple(javaClass, container.quoteDepth, container.listDepth)

/**
 * §7, "Taps": the container clears a selection on the same tap that reaches a link, so whether text was
 * selected is recorded when the finger goes down, before anything else sees the event.
 */
private class TapGate {
    var selectedAtDown = false
}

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
    val document = state.rendered
    val blocks = document.blocks
    var sheet by remember(state.text) { mutableStateOf<Sheet?>(null) }
    var confirmDelete by remember { mutableStateOf<Comment?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var emphasized by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // §7, "State": a plain SelectionState, never rememberSelectionState(), whose saved state would hold
    // every selected text with its annotations. A selection is not kept through a rotation.
    val selection = remember(state.text.sha256) { SelectionState() }
    val sourceIndex = remember(source) { SourceIndex(source) }
    // §7, "The bar": selectedTexts is rebuilt on every change of the selection.
    val selected by remember(selection) { derivedStateOf { selection.selectedTexts.isNotEmpty() } }
    val current by remember(selection, document, sourceIndex) {
        derivedStateOf { sourceSelection(selection.selectedTexts, document, sourceIndex) }
    }
    val gate = remember(selection) { TapGate() }

    val located = remember(state.comments, state.rendered) { locate(state.comments, source, blocks) }

    LaunchedEffect(emphasized) {
        if (emphasized != null) {
            delay(EMPHASIS_MS)
            emphasized = null
        }
    }

    // FR-103, FR-90: the anchor of the selection's source text; null while it is too long (FR-26).
    fun selectionAnchor(): Anchor? = current?.range?.let { Anchor.fromSourceRange(source, it.first, it.last + 1) }

    // FR-104: opening the editor for a selection clears the selection.
    fun startComment(anchor: Anchor) {
        selection.clear()
        sheet = Sheet.New(anchor)
    }

    // FR-88: while text is selected, Back clears the selection and the document stays.
    BackHandler(enabled = selected) { selection.clear() }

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
        // FR-84: only while text is selected; the document area ends above it.
        bottomBar = { current?.let { SelectionBar(it.summary, onComment = { selectionAnchor()?.let(::startComment) }) } },
    ) { padding ->
        val commentLabel = stringResource(R.string.action_comment)
        val density = LocalDensity.current
        val edgeScroll = remember(density) { EdgeBringIntoViewSpec(with(density) { EDGE_SCROLL.toPx() }) }
        SelectionContainer(
            state = selection,
            modifier = Modifier
                // FR-86: no Select all: in Compose 1.13.0 it selects only the blocks drawn on the screen.
                .filterTextContextMenuComponents { it.key != TextContextMenuKeys.SelectAllKey }
                // FR-12: Comment in the selection menu, after Copy, only while the selection is not too long.
                .appendTextContextMenuComponents {
                    if (current?.summary?.tooLong == false) {
                        separator()
                        item(CommentMenuKey, commentLabel) {
                            val anchor = selectionAnchor()
                            close()
                            anchor?.let(::startComment)
                        }
                        separator()
                    }
                }
                .fillMaxSize()
                // §7, "Layout": the container takes the screen's padding, so its bounds are the document area
                // that the handles and the edge scrolling use (FR-89).
                .padding(padding)
                .testTag(DOCUMENT_TAG)
                .semantics {
                    isTraversalGroup = true
                    traversalIndex = DOCUMENT_TRAVERSAL
                }
                .pointerInput(selection, gate) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        gate.selectedAtDown = selection.selectedTexts.isNotEmpty()
                    }
                },
        ) {
            CompositionLocalProvider(LocalBringIntoViewSpec provides edgeScroll) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = SIDE_MARGIN, end = SIDE_MARGIN, top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // §7: one item per block of the render model; a text's selection survives scrolling, because
                    // selected items stay composed while scrolled away (FR-102).
                    itemsIndexed(blocks, contentType = { _, block -> block.shape() }) { bi, block ->
                        val inBlock = located.filter { it.block == bi }
                        BlockView(
                            index = bi,
                            block = block,
                            highlightsFor = { text -> highlights(text, inBlock) },
                            emphasized = emphasized,
                            gate = gate,
                            onTapHighlight = { ids -> sheet = Sheet.List(ids.toSet()) },
                            onTapLink = onLink,
                        )
                    }
                }
            }
        }
    }

    when (val s = sheet) {
        is Sheet.New -> CommentEditor(
            quote = s.anchor.selectedText,
            initial = "",
            onCancel = { sheet = null },
            onSave = { text -> model.addComment(s.anchor, text); sheet = null },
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

/**
 * The selected pieces as a source range (§7, "Source positions"), with the bar's data, or null when
 * nothing is selected or the pieces disagree, so that no Comment is offered.
 */
private fun sourceSelection(pieces: List<AnnotatedString>, document: MarkdownDocument, index: SourceIndex): SourceSelection? {
    val rendered = decode(pieces) ?: return null
    val range = document.sourceRange(rendered.first, rendered.start, rendered.last, rendered.endExclusive) ?: return null
    return SourceSelection(range, index.summary(range))
}

/**
 * FR-89: scrolls while the dragged handle (the rectangle the selection asks to bring into view) is within
 * [edge] pixels of the start or the end of the list, instead of only once it leaves the list. Wide
 * tables and code blocks read it too, so a handle near their side may scroll them sideways (§2.5).
 */
private class EdgeBringIntoViewSpec(private val edge: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val nearStart = offset < edge
        val nearEnd = offset + size > containerSize - edge
        return when {
            nearStart && !nearEnd -> offset - edge
            nearEnd && !nearStart -> offset + size - (containerSize - edge)
            else -> 0f
        }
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
                    Text(
                        lineRange(c.anchor.line, c.anchor.endLine),
                        style = MaterialTheme.typography.labelMedium.scaledBy(scale),
                        color = MaterialTheme.colorScheme.primary,
                    )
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
    index: Int,
    block: Block,
    highlightsFor: (RenderedText) -> List<Highlight>,
    emphasized: String?,
    gate: TapGate,
    onTapHighlight: (List<String>) -> Unit,
    onTapLink: LinkHandler,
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
                // FR-83: bullets, list numbers and checkboxes are generated glyphs, never selected or copied.
                c.marker?.let { DisableSelection { Text(it, style = MaterialTheme.typography.bodyLarge.scaledBy(scale)) } }
            }
        }
        Box(Modifier.weight(1f)) {
            val typography = MaterialTheme.typography

            @Composable
            fun text(ti: Int, text: RenderedText, style: TextStyle) = BlockText(
                ref = TextRef(index, ti),
                text = text,
                style = style.scaledBy(scale),
                highlights = highlightsFor(text),
                emphasized = emphasized,
                gate = gate,
                onTapHighlight = onTapHighlight,
                onTapLink = onTapLink,
            )

            when (block) {
                is Block.Paragraph -> text(0, block.text, typography.bodyLarge)
                is Block.Heading -> text(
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
                    // FR-62: front matter gets a label, outside every selection (FR-83); the block stays commentable.
                    if (block.frontMatter) {
                        DisableSelection {
                            Text(
                                stringResource(R.string.front_matter),
                                style = typography.labelMedium.scaledBy(scale),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    val codeBackground = MaterialTheme.colorScheme.surfaceVariant
                    Surface(color = codeBackground, shape = MaterialTheme.shapes.small) {
                        // FR-08: wide code scrolls horizontally, with a fade where more is hidden.
                        val scroll = rememberScrollState()
                        Box(Modifier.edgeFade(scroll, codeBackground).horizontalScroll(scroll).padding(12.dp)) {
                            text(0, block.text, typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
                        }
                    }
                }
                is Block.ThematicBreak -> HorizontalDivider(Modifier.padding(vertical = 8.dp))
                is Block.Table -> TableView(block) { ti, text, header ->
                    text(ti, text, typography.bodyMedium.copy(fontWeight = if (header) FontWeight.SemiBold else null))
                }
            }
        }
    }
}

/** [cell] gets each cell's index among the table's texts: the header cells, then each row's cells (Block.Table.texts). */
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
        var rowStart = 0
        rows.forEachIndexed { r, row ->
            Row {
                for (col in 0 until columns) {
                    val text = row.getOrNull(col)
                    Box(Modifier.width(widths[col]).padding(horizontal = 8.dp, vertical = 6.dp)) {
                        if (text != null) cell(rowStart + col, text, r == 0)
                    }
                }
            }
            rowStart += row.size
            HorizontalDivider(Modifier.width(widths.fold(0.dp) { a, w -> a + w }), color = border)
        }
    }
}

/** The text's latest layout, read by its tap detector; not state, since nothing is drawn from it. */
private class LayoutHolder {
    var result: TextLayoutResult? = null
}

/**
 * One selectable text of the document (§7, "Reading surface"): a [Text] inside the document's selection
 * container, marked with its key and positions so that a selection maps back to the source.
 */
@Composable
private fun BlockText(
    ref: TextRef,
    text: RenderedText,
    style: TextStyle,
    highlights: List<Highlight>,
    emphasized: String?,
    gate: TapGate,
    onTapHighlight: (List<String>) -> Unit,
    onTapLink: LinkHandler,
) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    // §7, "Source positions": built inside the item.
    val annotated = remember(ref, text, highlights, emphasized, colors, dark) {
        marked(ref, styled(text, highlights, emphasized, colors.primary, colors.surfaceVariant, dark))
    }
    val layout = remember { LayoutHolder() }
    val tapHighlight by rememberUpdatedState(onTapHighlight)
    val tapLink by rememberUpdatedState(onTapLink)
    val hasLinks = text.styles.any { it.style == InlineStyle.LINK }

    val taps = if (!hasLinks && highlights.isEmpty()) Modifier else Modifier.pointerInput(text, highlights, gate) {
        detectTapsWithoutConsuming { position ->
            // FR-87: with text selected when the finger went down, the tap only clears the selection.
            if (gate.selectedAtDown) return@detectTapsWithoutConsuming
            val at = layout.result?.getOffsetForPosition(position) ?: return@detectTapsWithoutConsuming
            val hit = highlights.filter { at >= it.range.first && at <= it.range.last + 1 }.flatMap { it.ids }
            // FR-43, FR-45: a tap on a link is a link tap, inside a highlighted passage too, and the
            // passage's comments stay one tap away.
            val link = text.styles.firstOrNull { it.style == InlineStyle.LINK && at >= it.start && at <= it.end }
            if (link != null) {
                tapLink(link.destination, if (hit.isNotEmpty()) ({ tapHighlight(hit) }) else null)
                return@detectTapsWithoutConsuming
            }
            // FR-15: a tap elsewhere in a highlighted passage shows its comments.
            if (hit.isNotEmpty()) tapHighlight(hit)
        }
    }

    Text(annotated, modifier = taps, style = style.copy(color = colors.onBackground), onTextLayout = { layout.result = it })
}

/**
 * §7, "Taps": a tap that consumes nothing, so the selection container still sees it, and ignores long
 * presses, which select (FR-44): the finger goes up within the long-press timeout without moving
 * beyond the touch slop.
 */
private suspend fun PointerInputScope.detectTapsWithoutConsuming(onTap: (Offset) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown(requireUnconsumed = false)
    while (true) {
        val event = awaitPointerEvent()
        val change = event.changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
        if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) return@awaitEachGesture
        if (change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis) return@awaitEachGesture
        if (change.changedToUpIgnoreConsumed()) {
            onTap(change.position)
            return@awaitEachGesture
        }
    }
}

/** The text with its inline styles and its highlights (FR-106; the jump emphasis, FR-107). */
private fun styled(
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
