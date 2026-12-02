// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.net.Uri
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.fredericgil.glosa.anchoring.Anchor
import io.github.fredericgil.glosa.ui.DOCUMENT_TAG
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md §2.6, US-22: with TalkBack, each paragraph, heading, table cell and code block offers
 * "Comment on this …", which opens the editor with the whole block as the passage (FR-91; §3.2, rule 7),
 * or shows M2 at the bottom when the block's source text is longer than 4,096 units (FR-26); a block
 * holding a commented passage offers "Show comments", which lists the comments of every passage in it
 * under the block's title with no ⋮ (FR-92, FR-52, FR-53), and has the state "Has comments" (FR-93).
 */
@RunWith(AndroidJUnit4::class)
class BlockActionsTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }

    private fun text(id: Int, vararg args: Any): String = rule.activity.getString(id, *args)

    /** A heading on line 1, a paragraph on line 3, a table on lines 5–7, a code block on lines 9–12, a paragraph on line 14. */
    private val blocks = listOf(
        "# Heading *one*",
        "",
        "Plain **bold** text.",
        "",
        "| Name | Size |",
        "|------|------|",
        "| **alpha** beta | 10 |",
        "",
        "```",
        "val x = 1",
        "val y = 2",
        "```",
        "",
        "The orchard has apples and the garden has roses.",
        "",
        "Run ${System.nanoTime()}",
    ).joinToString("\n", postfix = "\n")

    private fun open(content: String) {
        val file = File(rule.activity.cacheDir, FILE).apply { writeText(content) }
        rule.runOnUiThread { model.open(Uri.fromFile(file)) }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Document }
        rule.waitForIdle()
    }

    private fun comments() = (model.screen as Screen.Document).comments

    /** Comments on the first occurrence of [word] in the source. */
    private fun comment(word: String, comment: String) {
        val count = comments().size
        rule.runOnUiThread {
            val source = (model.screen as Screen.Document).text.text
            val start = source.indexOf(word)
            model.addComment(Anchor.fromSourceRange(source, start, start + word.length)!!, comment)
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

    private fun pressBack() {
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        rule.waitForIdle()
    }

    /** The document text (the Text itself, not a wrapper) that contains [words]. */
    private fun block(words: String): SemanticsNodeInteraction = rule.onAllNodes(documentText(words)).onFirst()

    private fun actionsOf(words: String): List<String> =
        block(words).fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty().map { it.label }

    /** Runs the TalkBack action labelled [label] of the document text that contains [words], as TalkBack does. */
    private fun perform(words: String, label: String) {
        val action = block(words).fetchSemanticsNode().config[SemanticsActions.CustomActions].single { it.label == label }
        rule.runOnUiThread { action.action() }
        rule.waitForIdle()
    }

    private fun stateOf(words: String): String? = block(words).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** A node outside the document with exactly [shown]: the editor's quote shows line breaks as spaces. */
    private fun editorQuote(shown: String) = rule.onNode(hasText(shown) and !hasAnyAncestor(hasTestTag(DOCUMENT_TAG)))

    /**
     * Runs the block action [action] on the text that contains [words], checks that the editor shows
     * [expected], the block's source text, and saves a comment: its anchor quotes [expected] (FR-13).
     */
    private fun commentOnBlock(words: String, action: Int, expected: String) {
        open(blocks)
        val before = comments().size
        perform(words, text(action))
        editorQuote(expected.replace('\n', ' ')).assertExists()
        rule.onNode(hasSetTextAction()).performTextInput("Block note")
        rule.onNode(hasText(text(R.string.action_save)) and hasClickAction()).performClick()
        rule.waitUntil(TIMEOUT) { comments().size == before + 1 }
        assertEquals(expected, comments().last().anchor.selectedText)
    }

    @Test
    fun commentOnThisParagraphOpensTheEditorWithTheParagraphsSourceText() =
        commentOnBlock("Plain bold text.", R.string.action_comment_paragraph, "Plain **bold** text.")

    @Test
    fun commentOnThisHeadingOpensTheEditorWithTheHeadingsSourceText() =
        // §3.2 rule 1: from the first rendered character to the source end of the last one.
        commentOnBlock("Heading one", R.string.action_comment_heading, "Heading *one")

    @Test
    fun commentOnThisCellOpensTheEditorWithTheCellsSourceText() =
        commentOnBlock("alpha beta", R.string.action_comment_cell, "alpha** beta")

    @Test
    fun commentOnThisCodeBlockOpensTheEditorWithTheCodeBlocksSourceText() =
        commentOnBlock("val x = 1", R.string.action_comment_code, "val x = 1\nval y = 2")

    /** A paragraph that is one word of [length] characters, on line 3. */
    private fun longBlock(length: Int) = "# Long block ${System.nanoTime()}\n\n" + "w".repeat(length) + "\n"

    @Test
    fun theBlockActionOnABlockOf4097UnitsShowsM2AndOpensNoEditor() {
        open(longBlock(4_097))
        perform("wwww", text(R.string.action_comment_paragraph))
        rule.waitUntil(TIMEOUT) { rule.onAllNodes(hasText(text(R.string.msg_m2))).fetchSemanticsNodes().isNotEmpty() }
        // No editor: its comment field is the only text field.
        rule.onNode(hasSetTextAction()).assertDoesNotExist()
        assertEquals(0, comments().size)
    }

    @Test
    fun theBlockActionOnABlockOf4096UnitsOpensTheEditor() {
        open(longBlock(4_096))
        perform("wwww", text(R.string.action_comment_paragraph))
        rule.onNode(hasSetTextAction()).assertExists()
        rule.onNodeWithText(text(R.string.msg_m2)).assertDoesNotExist()
    }

    private fun moreMenus() =
        rule.onAllNodes(hasContentDescription(text(R.string.action_more)) and hasClickAction()).fetchSemanticsNodes().size

    @Test
    fun showCommentsOnAParagraphWithTwoPassagesListsBothUnderItsTitleWithNoMenu() {
        open(blocks)
        comment("apples", "About apples")
        comment("roses", "About roses")
        val screenMenus = moreMenus()
        perform("The orchard", text(R.string.action_show_comments))
        rule.onNodeWithText(text(R.string.comments_title_paragraph, 2)).assertExists()
        rule.onNodeWithText("About apples").assertExists()
        rule.onNodeWithText("About roses").assertExists()
        assertEquals(screenMenus, moreMenus(), "no ⋮ menu in a block's list")
    }

    @Test
    fun showCommentsOnAHeadingACellAndACodeBlockIsTitledAfterEach() {
        open(blocks)
        comment("one", "On the heading")
        comment("beta", "On the cell")
        comment("y = 2", "On the code")
        for ((words, title) in listOf(
            "Heading one" to R.string.comments_title_heading,
            "alpha beta" to R.string.comments_title_cell,
            "val x = 1" to R.string.comments_title_code,
        )) {
            perform(words, text(R.string.action_show_comments))
            rule.onNodeWithText(text(title, 1)).assertExists()
            pressBack()
        }
    }

    @Test
    fun onlyACommentedBlockHasCommentsAndOffersShowComments() {
        open(blocks)
        comment("apples", "About apples")
        val hasComments = text(R.string.state_has_comments)
        assertEquals(hasComments, stateOf("The orchard"))
        assertEquals(listOf(text(R.string.action_comment_paragraph), text(R.string.action_show_comments)), actionsOf("The orchard"))
        assertNull(stateOf("Plain bold text."))
        assertEquals(listOf(text(R.string.action_comment_paragraph)), actionsOf("Plain bold text."))
        assertNull(stateOf("Heading one"))
        assertEquals(listOf(text(R.string.action_comment_heading)), actionsOf("Heading one"))
    }

    private companion object {
        const val TIMEOUT = 10_000L
        const val FILE = "block_actions.md"
    }
}
