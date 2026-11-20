// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult

/** Taps (or long-presses) the middle of [word]'s second letter in the document text that contains it. */
fun ComposeTestRule.touchWord(word: String, long: Boolean = false) {
    val node = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText) and hasText(word, substring = true))
    val semantics = node.fetchSemanticsNode()
    val layouts = mutableListOf<TextLayoutResult>()
    semantics.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
    val box = layouts.first().getBoundingBox(semantics.config[SemanticsProperties.EditableText].text.indexOf(word) + 1)
    node.performTouchInput { if (long) longClick(box.center) else click(box.center) }
    waitForIdle()
}
