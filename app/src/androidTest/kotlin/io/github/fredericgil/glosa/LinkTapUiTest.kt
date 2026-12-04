// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.net.Uri
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.fredericgil.glosa.anchoring.Anchor
import java.io.File
import kotlin.math.abs
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/spec.md FR-11, FR-43, FR-44, FR-45, FR-51, FR-64: a tap on a link asks first; inside a
 * commented passage the comments stay one tap away; a long press selects and opens nothing; an
 * address with a user part before the host names the site it really goes to; an address with hidden
 * characters warns about them. FR-87: while text is selected, a tap on a link only clears the
 * selection. NFR-38: D4 keeps v0.2.0's order of buttons. Run on the reading surface of v0.3 (§7).
 */
@RunWith(AndroidJUnit4::class)
class LinkTapUiTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private lateinit var model: AppViewModel
    private fun text(id: Int) = rule.activity.getString(id)

    @Before
    fun openDocumentWithComments() {
        model = ViewModelProvider(rule.activity)[AppViewModel::class.java]
        // A fresh document each run: comments are stored per document version.
        val file = File(rule.activity.cacheDir, "links.md").apply {
            writeText(
                "# Links ${System.nanoTime()}\n\nRead the [map](https://example.com/map) today.\n\n" +
                    "See [notes](notes.md) here.\n\nAlso [site](https://example.org/) here.\n\n" +
                    "Mind the [trap](https://google.com@other.example/login) here.\n\n" +
                    "Look at the [ghost](https://example.net/a\u200Bb) here.\n",
            )
        }
        rule.runOnUiThread { model.open(Uri.fromFile(file)) }
        rule.waitUntil(10_000) { model.screen is Screen.Document }
        rule.runOnUiThread {
            val source = (model.screen as Screen.Document).text.text
            val map = source.indexOf("map")
            val notes = source.indexOf("notes")
            model.addComment(Anchor.fromSourceRange(source, map, map + 3)!!, "Map comment")
            model.addComment(Anchor.fromSourceRange(source, notes, notes + 5)!!, "Notes comment")
        }
        rule.waitUntil(10_000) { (model.screen as? Screen.Document)?.comments?.size == 2 }
    }

    @After
    fun removeDocument() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(10_000) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.forEach(model::removeRecent) }
    }

    @Test
    fun aLinkThatIsAWholeCommentedPassageOffersItsComments() {
        rule.touchWord("map")
        rule.onNodeWithText(text(R.string.dialog_d4)).assertExists()
        rule.onNodeWithText(text(R.string.action_show_comments)).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(text(R.string.dialog_d4)).assertDoesNotExist()
        rule.onNodeWithText("Map comment").assertExists()
    }

    // NFR-38: v0.2.0's order, Show comments · Cancel · Open, with Cancel between the two actions. At
    // the default text size the three fit on one line.
    @Test
    fun theCommentsActionStandsLeftOfCancelAndOpen() {
        rule.touchWord("map")
        val (show, cancel, open) = listOf(R.string.action_show_comments, R.string.action_cancel, R.string.action_open_link)
            .map { rule.onNodeWithText(text(it)).fetchSemanticsNode().boundsInRoot }
        assertTrue(abs(show.top - open.top) < 1f && abs(cancel.top - open.top) < 1f, "the three buttons are on one line")
        assertTrue(show.right <= cancel.left && cancel.right <= open.left, "Show comments, Cancel, Open from left to right")
    }

    @Test
    fun aLinkOutsideAnyCommentAsksWithoutTheCommentsAction() {
        rule.touchWord("site")
        rule.onNodeWithText(text(R.string.dialog_d4)).assertExists()
        rule.onNodeWithText(text(R.string.action_show_comments)).assertDoesNotExist()
    }

    private fun selectionBarShown() =
        rule.onAllNodes(hasText(text(R.string.action_comment)) and hasClickAction()).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aLongPressOnALinkSelectsAndOpensNothing() {
        rule.touchWord("map", long = true)
        rule.onNodeWithText(text(R.string.dialog_d4)).assertDoesNotExist()
        rule.onNodeWithText("Map comment").assertDoesNotExist()
        // FR-44: the long press started a selection, on line 3.
        rule.onNodeWithText(rule.activity.getString(R.string.anchor_line, 3)).assertExists()
    }

    @Test
    fun whileTextIsSelectedATapOnALinkOnlyClearsTheSelection() {
        rule.touchWord("today", long = true)
        assertTrue(selectionBarShown(), "the long press selected text")
        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("site")
        rule.onNodeWithText(text(R.string.dialog_d4)).assertDoesNotExist()
        assertFalse(selectionBarShown(), "the tap cleared the selection")
        // With nothing selected, the next tap acts as FR-11 says.
        rule.mainClock.advanceTimeBy(1_000)
        rule.touchWord("site")
        rule.onNodeWithText(text(R.string.dialog_d4)).assertExists()
    }

    @Test
    fun aLinkGlosaDoesNotOpenInsideACommentShowsTheComments() {
        rule.touchWord("notes")
        rule.onNodeWithText("Notes comment").assertExists()
        rule.onNodeWithText(text(R.string.msg_m6)).assertDoesNotExist()
    }

    @Test
    fun anAddressWithAUserPartWarnsWhereItReallyGoes() {
        rule.touchWord("trap")
        rule.onNodeWithText(text(R.string.dialog_d4)).assertExists()
        rule.onNodeWithText(rule.activity.getString(R.string.warning_w1, "other.example")).assertExists()
        rule.onNodeWithText(text(R.string.action_open_link)).assertExists()
    }

    @Test
    fun aLinkWithoutAUserPartHasNoWarning() {
        rule.touchWord("site")
        rule.onNodeWithText(rule.activity.getString(R.string.warning_w1, "example.org")).assertDoesNotExist()
    }

    @Test
    fun anAddressWithHiddenCharactersWarnsAndShowsTheirCodes() {
        rule.touchWord("ghost")
        rule.onNodeWithText(text(R.string.warning_w2)).assertExists()
        rule.onNodeWithText("https://example.net/a<U+200B>b").assertExists()
        rule.onNodeWithText(text(R.string.action_open_link)).assertExists()
    }

    @Test
    fun anAddressWithoutHiddenCharactersHasNoHiddenWarning() {
        rule.touchWord("site")
        rule.onNodeWithText(text(R.string.warning_w2)).assertDoesNotExist()
    }
}
