// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.snapshotFlow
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
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.fredericgil.glosa.AppViewModel
import io.github.fredericgil.glosa.DocumentTap
import io.github.fredericgil.glosa.R
import io.github.fredericgil.glosa.Screen
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.anchoring.Comment
import io.github.fredericgil.glosa.anchoring.Highlight
import io.github.fredericgil.glosa.anchoring.PassageIndex
import io.github.fredericgil.glosa.anchoring.Placed
import io.github.fredericgil.glosa.anchoring.ReadingPosition
import io.github.fredericgil.glosa.anchoring.SelectionSummary
import io.github.fredericgil.glosa.anchoring.SourceIndex
import io.github.fredericgil.glosa.documentTap
import io.github.fredericgil.glosa.exportClip
import io.github.fredericgil.glosa.markdown.Block
import io.github.fredericgil.glosa.markdown.InlineStyle
import io.github.fredericgil.glosa.markdown.LinkTarget
import io.github.fredericgil.glosa.markdown.MarkdownDocument
import io.github.fredericgil.glosa.markdown.RenderedText
import io.github.fredericgil.glosa.markdown.TextRef
import io.github.fredericgil.glosa.markdown.passageOf
import io.github.fredericgil.glosa.markdown.sourceRange
import io.github.fredericgil.glosa.restoredOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Dialog D4 for an openable link (FR-11), shown by the app; [showComments] is set when the link lies in a
 * commented passage, for D4's "Show comments" (FR-43, FR-63).
 */
typealias ConfirmLink = (target: LinkTarget.Open, showComments: (() -> Unit)?) -> Unit

/** What the selection bar and Comment act on: the selection's source range and the bar's data (FR-84, FR-85). */
private data class SourceSelection(val range: IntRange, val summary: SelectionSummary)

private sealed interface Sheet {
    data class New(val anchor: Anchor) : Sheet
    data class Edit(val comment: Comment) : Sheet

    /**
     * FR-17: all comments ([only] null); FR-15, FR-92: only the comments [only], of a tapped passage or
     * of a block. [title] says which (FR-52).
     */
    data class List(val only: Set<String>? = null, @param:StringRes val title: Int = R.string.comments_title) : Sheet
}

/** The kind of block a text belongs to: its TalkBack Comment action (FR-91) and its comment list's title (FR-52). */
private enum class BlockKind(@param:StringRes val comment: Int, @param:StringRes val title: Int) {
    /** A paragraph, also inside a list item or a quote (§2.6). */
    PARAGRAPH(R.string.action_comment_paragraph, R.string.comments_title_paragraph),
    HEADING(R.string.action_comment_heading, R.string.comments_title_heading),
    CELL(R.string.action_comment_cell, R.string.comments_title_cell),

    /** A code block, the front matter included (§2.6). */
    CODE(R.string.action_comment_code, R.string.comments_title_code),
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
 * docs/spec.md §3.1, restore rule, once the list is laid out: item [position]`.topBlock` at the top
 * again, its offset kept only while smaller than the item's height, without an animation (FR-79).
 */
private suspend fun LazyListState.restore(position: ReadingPosition) {
    val layout = snapshotFlow { layoutInfo }.first { it.totalItemsCount > 0 }
    val height = layout.visibleItemsInfo.firstOrNull { it.index == position.topBlock }?.size
    val offset = restoredOffset(position.topOffset, height)
    if (firstVisibleItemIndex != position.topBlock || firstVisibleItemScrollOffset != offset) {
        scrollToItem(position.topBlock, offset)
    }
}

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
    onLink: ConfirmLink,
) {
    val source = state.text.text
    val document = state.rendered
    val blocks = document.blocks
    var sheet by remember(state.text) { mutableStateOf<Sheet?>(null) }
    var confirmDelete by remember { mutableStateOf<Comment?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var emphasized by remember { mutableStateOf<String?>(null) }
    // FR-79 to FR-81: every open of a version, and a recreated screen, starts at its reading position from
    // the first frame, with no scrolling; with no position, at the top. The keys keep one document's scroll
    // out of the next, and start a new open of the shown version from its saved position again.
    val listState = remember(state.text.sha256, state.openId) {
        val start = model.readingPosition(state)
        LazyListState(start?.topBlock ?: 0, start?.topOffset ?: 0)
    }
    val covered = model.pages.isNotEmpty()
    val scope = rememberCoroutineScope()

    LaunchedEffect(listState, covered) {
        // FR-78: while Settings or About covers the document, the position saved when it opened stands.
        if (covered) return@LaunchedEffect
        // §3.1, restore rule, after the first layout; also on the way back from a page, where a new text
        // size or theme changed the blocks' heights (FR-79).
        model.readingPosition(state)?.let { listState.restore(it) }
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (block, offset) -> model.trackPosition(state, block, offset) }
    }
    // FR-78: another app, the screen locked, or a rotation.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { model.saveReadingPosition() }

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

    // §7, "Highlights": where each commented passage lies, in every text it touches (FR-106, FR-15, FR-92).
    val passages = remember(document, state.comments) { PassageIndex(document, state.comments) }
    val m2 = stringResource(R.string.msg_m2)
    val m6 = stringResource(R.string.msg_m6)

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

    // FR-15, FR-63: the comments of a passage, under "Comments on this passage (N)" (FR-52).
    fun showPassage(ids: List<String>) {
        sheet = Sheet.List(ids.toSet(), R.string.comments_title_passage)
    }

    // What a tap on the document does: FR-87, FR-11, FR-41, FR-43, FR-45, FR-15.
    fun tapped(tap: DocumentTap, passage: List<String>) {
        when (tap) {
            DocumentTap.ClearOnly, DocumentTap.None -> Unit
            is DocumentTap.Confirm -> onLink(tap.target, if (tap.withComments) ({ showPassage(passage) }) else null)
            is DocumentTap.ShowComments -> showPassage(tap.ids)
            DocumentTap.Refused -> scope.launch { snackbar.showSnackbar(m6) }
        }
    }

    // FR-91: the editor with the whole block as the passage (§3.2, rule 7); FR-26: M2 at the bottom if
    // the block's source text is too long.
    fun commentOnBlock(ref: TextRef) {
        val range = document.passageOf(ref) ?: return
        if (sourceIndex.summary(range).tooLong) {
            scope.launch { snackbar.showSnackbar(m2) }
            return
        }
        Anchor.fromSourceRange(source, range.first, range.last + 1)?.let { sheet = Sheet.New(it) }
    }

    // FR-92: the comments of every passage in the block, titled after the block (FR-52).
    fun showBlockComments(ref: TextRef, kind: BlockKind) {
        val ids = passages.commentsIn(ref)
        if (ids.isNotEmpty()) sheet = Sheet.List(ids.toSet(), kind.title)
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
                        BlockView(
                            index = bi,
                            block = block,
                            passages = passages,
                            emphasized = emphasized,
                            gate = gate,
                            onTap = { tap, passage -> tapped(tap, passage) },
                            onComment = { ref -> commentOnBlock(ref) },
                            onShowComments = { ref, kind -> showBlockComments(ref, kind) },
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
            comments = passages.placed.filter { s.only == null || it.comment.id in s.only },
            title = s.title,
            showsAll = s.only == null,
            onDismiss = { sheet = null },
            onJump = { p ->
                sheet = null
                scope.launch {
                    // FR-18: the block where the passage starts; FR-107: every part of it emphasised.
                    listState.animateScrollToItem(p.startBlock)
                    emphasized = p.comment.id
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
            // FR-96: marked as sensitive.
            context.getSystemService(ClipboardManager::class.java).setPrimaryClip(exportClip(text))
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
                // NFR-26: the buttons stack when a label does not fit, and the content scrolls.
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(pluralStringResource(R.plurals.export_body, state.comments.size, state.comments.size))
                    ButtonPair {
                        OutlinedButton(onClick = { exporting = false; copyText() }) { Text(stringResource(R.string.action_copy)) }
                        OutlinedButton(onClick = { exporting = false; shareText() }) { Text(stringResource(R.string.action_share)) }
                    }
                    Text(stringResource(R.string.export_file_body), modifier = Modifier.padding(top = 8.dp))
                    ButtonPair {
                        OutlinedButton(onClick = { exporting = false; shareFile() }) { Text(stringResource(R.string.action_share_file)) }
                        OutlinedButton(onClick = {
                            exporting = false
                            model.annotatedCopy()?.let { (name, _) -> saveLauncher.launch(name) }
                        }) { Text(stringResource(R.string.action_save_file)) }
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
    comments: List<Placed>,
    @StringRes title: Int,
    showsAll: Boolean,
    onDismiss: () -> Unit,
    onJump: (Placed) -> Unit,
    onEdit: (Comment) -> Unit,
    onDelete: (Comment) -> Unit,
    onDeleteAll: () -> Unit,
) {
    val scale = LocalTextScale.current
    val navigationBar = navigationBarHeight()
    // §5: the list ends above the system navigation bar (NFR-26). Opened half way, a long list would
    // run off the bottom of the screen and show through the bar, so it opens at its full height.
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        // FR-52: the title says whether the list shows all comments, one passage's or one block's, with the count.
        // FR-53: "Delete all comments" sits in its menu, only in the full list and while there are comments.
        Row(Modifier.fillMaxWidth().padding(start = 24.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(title, comments.size),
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
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 24.dp + navigationBar),
                style = MaterialTheme.typography.bodyLarge.scaledBy(scale),
            )
            return@ModalBottomSheet
        }
        HorizontalDivider()
        LazyColumn(Modifier.padding(bottom = navigationBar), contentPadding = PaddingValues(bottom = 24.dp)) {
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
    passages: PassageIndex,
    emphasized: String?,
    gate: TapGate,
    onTap: (DocumentTap, passage: List<String>) -> Unit,
    onComment: (TextRef) -> Unit,
    onShowComments: (TextRef, BlockKind) -> Unit,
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
            fun text(ti: Int, kind: BlockKind, text: RenderedText, style: TextStyle) = BlockText(
                ref = TextRef(index, ti),
                kind = kind,
                text = text,
                style = style.scaledBy(scale),
                passages = passages,
                emphasized = emphasized,
                gate = gate,
                onTap = onTap,
                onComment = onComment,
                onShowComments = onShowComments,
            )

            when (block) {
                is Block.Paragraph -> text(0, BlockKind.PARAGRAPH, block.text, typography.bodyLarge)
                is Block.Heading -> text(
                    0,
                    BlockKind.HEADING,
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
                        Column {
                            // FR-109: the info string, whole and wrapped, outside every selection; L3 and L5 bound it.
                            val label = block.label
                            if (label != null) {
                                DisableSelection {
                                    Text(
                                        label.text,
                                        modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp),
                                        style = typography.labelMedium.scaledBy(scale),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            // FR-08: wide code scrolls horizontally, with a fade where more is hidden.
                            val scroll = rememberScrollState()
                            val top = if (label != null) 4.dp else 12.dp
                            Box(
                                Modifier.edgeFade(scroll, codeBackground).horizontalScroll(scroll)
                                    .padding(start = 12.dp, top = top, end = 12.dp, bottom = 12.dp),
                            ) {
                                text(0, BlockKind.CODE, block.text, typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
                            }
                        }
                    }
                }
                is Block.ThematicBreak -> HorizontalDivider(Modifier.padding(vertical = 8.dp))
                is Block.Table -> TableView(block) { ti, text, header ->
                    text(ti, BlockKind.CELL, text, typography.bodyMedium.copy(fontWeight = if (header) FontWeight.SemiBold else null))
                }
            }
        }
    }
}

/** [cell] gets each cell's index among the table's texts: the header cells, then each row's cells (Block.Table.texts). */
@Composable
private fun TableView(table: Block.Table, cell: @Composable (index: Int, text: RenderedText, header: Boolean) -> Unit) {
    val rows = listOf(table.header) + table.rows
    // FR-110: a row may have more cells than the header; the extra columns have an empty header cell.
    val columns = rows.maxOf { it.size }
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
 * container, marked with its key and positions so that a selection maps back to the source, with its
 * commented passages highlighted (FR-106) and its TalkBack actions and state (FR-91 to FR-93).
 */
@Composable
private fun BlockText(
    ref: TextRef,
    kind: BlockKind,
    text: RenderedText,
    style: TextStyle,
    passages: PassageIndex,
    emphasized: String?,
    gate: TapGate,
    onTap: (DocumentTap, passage: List<String>) -> Unit,
    onComment: (TextRef) -> Unit,
    onShowComments: (TextRef, BlockKind) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = LocalDarkTheme.current
    val highlights = passages.highlights(ref)
    // FR-107: only the texts that the emphasised passage touches are drawn again.
    val emphasis = emphasized?.takeIf { id -> highlights.any { it.commentId == id } }
    // §7, "Source positions": built inside the item.
    val annotated = remember(ref, text, highlights, emphasis, colors, dark) {
        marked(ref, styled(text, highlights, emphasis, colors.primary, colors.onBackground, colors.surfaceVariant, dark, kind == BlockKind.CODE))
    }
    val layout = remember { LayoutHolder() }
    val index by rememberUpdatedState(passages)
    val tap by rememberUpdatedState(onTap)
    val comment by rememberUpdatedState(onComment)
    val showComments by rememberUpdatedState(onShowComments)
    val hasLinks = text.styles.any { it.style == InlineStyle.LINK }

    val taps = if (!hasLinks && highlights.isEmpty()) Modifier else Modifier.pointerInput(ref, text, highlights, gate) {
        detectTapsWithoutConsuming { position ->
            // FR-87 comes first: with text selected when the finger went down, the tap only clears it.
            val at = layout.result?.characterAt(position)
            val link = at?.let { c -> text.styles.firstOrNull { it.style == InlineStyle.LINK && c >= it.start && c < it.end } }
            // FR-15: the comments whose passage covers the tapped character, in whichever block it is.
            val passage = at?.let { index.commentsAt(ref, it) }.orEmpty()
            tap(documentTap(gate.selectedAtDown, link?.let { it.destination.orEmpty() }, passage), passage)
        }
    }

    // FR-91 to FR-93, on the Text itself, not a wrapper (§7, "TalkBack").
    val commentLabel = stringResource(kind.comment)
    val showLabel = stringResource(R.string.action_show_comments)
    val hasCommentsLabel = stringResource(R.string.state_has_comments)
    val commentable = text.text.isNotEmpty()
    val commented = highlights.isNotEmpty()
    val talkBack = if (!commentable) Modifier else Modifier.semantics {
        val actions = ArrayList<CustomAccessibilityAction>(2)
        actions += CustomAccessibilityAction(commentLabel) { comment(ref); true }
        if (commented) {
            actions += CustomAccessibilityAction(showLabel) { showComments(ref, kind); true }
            stateDescription = hasCommentsLabel
        }
        customActions = actions
    }

    Text(annotated, modifier = taps.then(talkBack), style = style.copy(color = colors.onBackground), onTextLayout = { layout.result = it })
}

/**
 * The character under [position], or null when the finger is beside the text, such as past the end of
 * a line: the caret offset nearest to the finger is before the character on its right half and after
 * it on its left half, so the character is the one at that offset or the one before it.
 */
private fun TextLayoutResult.characterAt(position: Offset): Int? {
    val length = layoutInput.text.length
    val caret = getOffsetForPosition(position)
    for (c in intArrayOf(caret, caret - 1)) {
        if (c in 0 until length && getBoundingBox(c).contains(position)) return c
    }
    return null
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

/**
 * The text with its inline styles and its highlights (FR-106), [emphasis] stronger (FR-107). Inside a
 * highlight, link text takes the [body] colour and keeps its underline (NFR-28); [inCodeBlock]: the
 * text sits on a code block's background.
 */
private fun styled(
    text: RenderedText,
    highlights: List<Highlight>,
    emphasis: String?,
    link: Color,
    body: Color,
    codeBackground: Color,
    dark: Boolean,
    inCodeBlock: Boolean,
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
    // The emphasised passage last, so a passage overlapping it does not cover its emphasis.
    for (h in highlights.sortedBy { it.commentId == emphasis }) {
        val color = highlightColor(strong = h.commentId == emphasis, dark = dark, code = inCodeBlock)
        addStyle(SpanStyle(color = body, background = color), h.start, h.endExclusive)
    }
}
