// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.net.Uri
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.fredericgil.glosa.anchoring.Anchor
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md FR-52, FR-53: the comment list says whether it shows all comments or one passage's,
 * and offers "Delete all comments" only in the full list. FR-15 and FR-87 on the reading surface of
 * v0.3: a tap on a commented passage shows its comments, but while text is selected it only clears
 * the selection.
 */
@RunWith(AndroidJUnit4::class)
class CommentListTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private lateinit var model: AppViewModel

    @Before
    fun openDocumentWithTwoComments() {
        model = ViewModelProvider(rule.activity)[AppViewModel::class.java]
        val file = File(rule.activity.cacheDir, "list.md").apply {
            writeText("# List ${System.nanoTime()}\n\nThe orchard has apples.\n\nThe garden has roses.\n")
        }
        rule.runOnUiThread { model.open(Uri.fromFile(file)) }
        rule.waitUntil(10_000) { model.screen is Screen.Document }
        rule.runOnUiThread {
            val source = (model.screen as Screen.Document).text.text
            for (word in listOf("apples", "roses")) {
                val at = source.indexOf(word)
                model.addComment(Anchor.fromSourceRange(source, at, at + word.length)!!, "About $word")
            }
        }
        rule.waitUntil(10_000) { (model.screen as? Screen.Document)?.comments?.size == 2 }
    }

    @After
    fun removeDocument() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(10_000) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.forEach(model::removeRecent) }
    }

    private fun moreMenus() =
        rule.onAllNodes(hasContentDescription(rule.activity.getString(R.string.action_more)) and hasClickAction()).fetchSemanticsNodes().size

    @Test
    fun theFullListSaysCommentsAndOffersDeleteAll() {
        val screenMenus = moreMenus()
        rule.onAllNodes(hasContentDescription("comment", substring = true, ignoreCase = true) and hasClickAction()).onFirst().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(rule.activity.getString(R.string.comments_title, 2)).assertExists()
        assertEquals(screenMenus + 1, moreMenus(), "the list adds its own ⋮ menu")
    }

    @Test
    fun aPassagesListSaysSoAndHasNoDeleteAll() {
        val screenMenus = moreMenus()
        rule.touchWord("apples")
        rule.onNodeWithText(rule.activity.getString(R.string.comments_title_passage, 1)).assertExists()
        rule.onNodeWithText("About apples").assertExists()
        assertEquals(screenMenus, moreMenus(), "no ⋮ menu in a passage's list")
    }

    private fun selectionBarShown() =
        rule.onAllNodes(hasText(rule.activity.getString(R.string.action_comment)) and hasClickAction()).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun whileTextIsSelectedATapOnAPassageOnlyClearsTheSelection() {
        val title = rule.activity.getString(R.string.comments_title_passage, 1)
        rule.touchWord("orchard", long = true)
        assertTrue(selectionBarShown(), "the long press selected text")
        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("apples")
        rule.onNodeWithText(title).assertDoesNotExist()
        assertFalse(selectionBarShown(), "the tap cleared the selection")
        // With nothing selected, the next tap shows the passage's comments (FR-15).
        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("apples")
        rule.onNodeWithText(title).assertExists()
    }
}
