// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import io.github.fredericgil.glosa.ui.DOCUMENT_TAG

/*
 * Touching the document as a finger does, on v0.3's reading surface (docs/spec.md §7): each text of the
 * document is a Text inside one selection container, the node tagged DOCUMENT_TAG.
 */

/** A text of the document (not of a bar, a sheet or a dialog) that contains [word]. */
fun documentText(word: String): SemanticsMatcher = hasText(word, substring = true) and hasAnyAncestor(hasTestTag(DOCUMENT_TAG))

private fun ComposeTestRule.documentNode(word: String): SemanticsNode = onAllNodes(documentText(word)).onFirst().fetchSemanticsNode()

/** Where character [charInWord] of [word] is drawn, in the document text that contains it: root coordinates. */
fun ComposeTestRule.pointOf(word: String, charInWord: Int = 1): Offset {
    val node = documentNode(word)
    val text = node.config[SemanticsProperties.Text].joinToString("") { it.text }
    val layouts = mutableListOf<TextLayoutResult>()
    node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
    return node.positionInRoot + layouts.first().getBoundingBox(text.indexOf(word) + charInWord).center
}

/** Taps (or long-presses) the middle of [word]'s second letter in the document text that contains it. */
fun ComposeTestRule.touchWord(word: String, long: Boolean = false) {
    val origin = documentNode(word).positionInRoot
    val at = pointOf(word) - origin
    onAllNodes(documentText(word)).onFirst().performTouchInput { if (long) longClick(at) else click(at) }
    waitForIdle()
}

/** A long press at [from] and, without lifting the finger, a drag to [to] (root coordinates), as a reviewer selects. */
fun ComposeTestRule.longPressAndDrag(from: Offset, to: Offset, steps: Int = 20) {
    val container = onAllNodes(hasTestTag(DOCUMENT_TAG)).onFirst()
    val origin = container.fetchSemanticsNode().positionInRoot
    container.performTouchInput {
        down(from - origin)
        val hold = viewConfiguration.longPressTimeoutMillis + 100
        var t = 0L
        while (t < hold) {
            moveBy(Offset.Zero, eventPeriodMillis)
            t += eventPeriodMillis
        }
        for (i in 1..steps) moveTo(lerp(from, to, i.toFloat() / steps) - origin, eventPeriodMillis)
        up()
    }
    waitForIdle()
}

/** A selection handle ("SelectionStart" or "SelectionEnd"), matched by key name: the key is internal to Compose. */
fun selectionHandle(which: String) = SemanticsMatcher("selection handle $which") { node ->
    node.config.any { (key, value) -> key.name == "SelectionHandleInfo" && value.toString().contains("handle=$which") }
}

/** Whether a selection handle is shown: a popup, so only in the unmerged tree. */
fun ComposeTestRule.hasSelectionHandles(): Boolean =
    onAllNodes(selectionHandle("Selection"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
