// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.net.Uri
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.ui.HighlightDark
import io.github.fredericgil.glosa.ui.HighlightEmphasisDark
import io.github.fredericgil.glosa.ui.HighlightEmphasisLight
import io.github.fredericgil.glosa.ui.HighlightLight
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md on the reading surface of v0.3, with `PassageIndex` placing each passage: a passage across
 * two paragraphs is highlighted in both (FR-106) and a tap on its second paragraph shows its comments
 * (FR-15); a link inside a commented passage gives D4 with "Show comments" (FR-43, FR-63), and a relative
 * link inside one shows the comments (FR-45); the jump from the comment list brings the block where the
 * passage starts on screen (FR-18).
 */
@RunWith(AndroidJUnit4::class)
class PassageTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }

    private fun text(id: Int, vararg args: Any): String = rule.activity.getString(id, *args)

    private fun open(content: String) {
        val file = File(rule.activity.cacheDir, FILE).apply { writeText(content) }
        rule.runOnUiThread { model.open(Uri.fromFile(file)) }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Document }
        rule.waitForIdle()
    }

    /** Comments on the source text from the start of [from] to the end of [to], with the text [comment]. */
    private fun comment(from: String, to: String, comment: String) {
        val count = (model.screen as Screen.Document).comments.size
        rule.runOnUiThread {
            val source = (model.screen as Screen.Document).text.text
            val start = source.indexOf(from)
            val end = source.indexOf(to, start) + to.length
            model.addComment(Anchor.fromSourceRange(source, start, end)!!, comment)
        }
        rule.waitUntil(TIMEOUT) { (model.screen as? Screen.Document)?.comments?.size == count + 1 }
        rule.waitForIdle()
    }

    @After
    fun removeDocument() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.filter { it.name == FILE }.forEach(model::removeRecent) }
        rule.waitForIdle()
    }

    /** Paragraphs on lines 3, 5, 7 and 9; the last one makes each run a new document version. */
    private val paragraphs = listOf(
        "# Passages",
        "",
        "The first paragraph ends here.",
        "",
        "The second paragraph starts here and see [notes](notes.md) now.",
        "",
        "Also read the [map](https://example.com/map) next.",
        "",
        "Outside every passage ${System.nanoTime()}.",
    ).joinToString("\n", postfix = "\n")

    /** The rendered ranges drawn with a highlight colour in the document text that contains [word]. */
    private fun highlighted(word: String): List<IntRange> {
        val node = rule.onAllNodes(documentText(word)).onFirst().fetchSemanticsNode()
        val annotated = node.config[SemanticsProperties.Text].first()
        val colours = setOf(HighlightLight, HighlightDark, HighlightEmphasisLight, HighlightEmphasisDark)
        return annotated.spanStyles.filter { it.item.background in colours }.map { it.start until it.end }
    }

    @Test
    fun aPassageAcrossTwoParagraphsIsHighlightedInBothAndATapOnTheSecondShowsItsComments() {
        open(paragraphs)
        comment("ends here.", "The second", "Across two paragraphs")
        val first = "The first paragraph ends here."
        assertEquals(listOf(first.indexOf("ends") until first.length), highlighted("first paragraph"))
        assertEquals(listOf(0 until "The second".length), highlighted("second paragraph"))
        assertEquals(emptyList<IntRange>(), highlighted("Outside every"))

        rule.touchWord("second")
        rule.onNodeWithText(text(R.string.comments_title_passage, 1)).assertExists()
        rule.onNodeWithText("Across two paragraphs").assertExists()
    }

    @Test
    fun aTapOutsideThePassageInTheSameParagraphShowsNothing() {
        open(paragraphs)
        comment("ends here.", "The second", "Across two paragraphs")
        rule.touchWord("starts")
        rule.onNodeWithText(text(R.string.comments_title_passage, 1)).assertDoesNotExist()
    }

    @Test
    fun aLinkInsideACommentedPassageGivesD4WithShowComments() {
        open(paragraphs)
        // The link is part of the passage, not all of it.
        comment("Also read", "next.", "Around the map")
        rule.touchWord("map")
        rule.onNodeWithText(text(R.string.dialog_d4)).assertExists()
        rule.onNodeWithText(text(R.string.action_show_comments)).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(text(R.string.dialog_d4)).assertDoesNotExist()
        rule.onNodeWithText(text(R.string.comments_title_passage, 1)).assertExists()
        rule.onNodeWithText("Around the map").assertExists()
    }

    @Test
    fun aRelativeLinkInsideAPassageShowsTheComments() {
        open(paragraphs)
        // The relative link is in the second paragraph of a passage across two.
        comment("ends here.", "now.", "Across to the notes")
        rule.touchWord("notes")
        rule.onNodeWithText(text(R.string.msg_m6)).assertDoesNotExist()
        rule.onNodeWithText(text(R.string.dialog_d4)).assertDoesNotExist()
        rule.onNodeWithText(text(R.string.comments_title_passage, 1)).assertExists()
        rule.onNodeWithText("Across to the notes").assertExists()
    }

    /** Ordinary paragraphs, each one source line starting with `ParaN`, until about 40 KB. */
    private fun longDocument(): String {
        val s = StringBuilder("# Long document ${System.nanoTime()}\n\n")
        var p = 1
        while (s.length < 40 * 1_024) {
            s.append("Para").append(p)
            repeat(20) { s.append(" review comment text") }
            s.append(".\n\n")
            p++
        }
        return s.toString()
    }

    @Test
    fun theJumpFromTheListBringsThePassagesFirstBlockOnScreen() {
        open(longDocument())
        // From the end of Para60 into Para61: the passage starts in Para60's block.
        comment("comment text.\n\nPara61 ", "Para61 review", "Far passage")
        assertTrue(rule.onAllNodes(documentText("Para60 ")).fetchSemanticsNodes().isEmpty(), "Para60 starts far off the screen")

        // The top bar's comments icon, labelled with the count.
        val comments = rule.activity.resources.getQuantityString(R.plurals.comment_count, 1, 1)
        rule.onNode(hasContentDescription(comments) and hasClickAction()).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(text(R.string.comments_title, 1)).assertExists()
        rule.onNodeWithText("Far passage").performClick()
        rule.waitForIdle()

        rule.onAllNodes(documentText("Para60 ")).onFirst().assertIsDisplayed()
    }

    private companion object {
        const val TIMEOUT = 10_000L
        const val FILE = "passages.md"
    }
}
