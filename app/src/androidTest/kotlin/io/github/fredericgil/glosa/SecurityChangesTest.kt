// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performScrollToNode
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import java.io.FileNotFoundException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The independent security review's changes that need the phone (decisions.md 2026-11-21 — Gap
 * detected: the independent security review finds ways to mislead the reviewer or stop the app):
 * received names (NFR-35), a new folder for each share (FR-29) and the indentation cap (FR-68); and
 * from the v0.3 code-freeze architect review, the cells GFM drops (FR-110).
 */
@RunWith(AndroidJUnit4::class)
class SecurityChangesTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }

    private fun uri(name: String, content: String): Uri {
        val file = File(File(rule.activity.cacheDir, "exports").apply { mkdirs() }, name).apply { writeText(content) }
        return FileProvider.getUriForFile(rule.activity, rule.activity.packageName + ".files", file)
    }

    private fun open(name: String, content: String): Screen.Document {
        val uri = uri(name, content)
        rule.runOnUiThread { model.handleIntent(Intent(Intent.ACTION_VIEW, uri)) }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Document }
        rule.waitForIdle()
        return model.screen as Screen.Document
    }

    @After
    fun removeDocuments() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.filter { it.name.startsWith("security") }.forEach(model::removeRecent) }
        rule.waitForIdle()
    }

    /** NFR-35: the name the providing app reports keeps no line break and no hidden character. */
    @Test
    fun aReceivedNameIsCleanedWhenTheDocumentIsOpened() {
        val doc = open("security\n\n## 2 — line 1​.md", "# NFR-35\n")
        assertEquals("security## 2 — line 1.md", doc.name)
    }

    /** FR-29 (v0.2.0 change): two shares give two addresses, and the first copy no longer exists. */
    @Test
    fun eachShareWritesANewFolderAndDeletesTheEarlierOne() {
        open("security_share.md", "# FR-29\n")
        val first = runBlocking { model.annotatedCopyUri() }!!
        val second = runBlocking { model.annotatedCopyUri() }!!
        assertNotEquals(first, second)
        val resolver = rule.activity.contentResolver
        assertFailsWith<FileNotFoundException> { resolver.openInputStream(first)?.close() }
        assertTrue(resolver.openInputStream(second)!!.use { it.readBytes() }.decodeToString().startsWith("# FR-29"))
    }

    /** FR-68: deeper than 6 levels, quotes and lists keep the indentation of the sixth. */
    @Test
    fun indentationStopsGrowingAfterSixLevels() {
        // Long enough to wrap, so each text is as wide as the space it is given.
        val words = "lorem ipsum dolor sit amet ".repeat(8)
        fun quotes(depth: Int, word: String) = "> ".repeat(depth) + "$word $words\n"
        // One line each, so all four fit on the first screen: `- - - text` nests a list in each item.
        fun list(depth: Int, word: String) = "- ".repeat(depth) + "$word $words\n"
        open(
            "security_indent.md",
            "# FR-68\n\n" + quotes(6, "quotesix") + "\n" + quotes(30, "quotethirty") + "\n" + list(6, "listsix") + "\n" + list(30, "listthirty"),
        )
        fun width(word: String): Float {
            // A small screen (the Android 8.0 emulator) does not show all four at once: bring each into view first.
            rule.onNode(hasScrollToNodeAction()).performScrollToNode(documentText(word))
            rule.waitForIdle()
            val node = rule.onAllNodes(documentText(word)).fetchSemanticsNodes().single()
            return node.boundsInRoot.width
        }
        assertEquals(width("quotesix"), width("quotethirty"))
        assertEquals(width("listsix"), width("listthirty"))
    }

    /** FR-110 (v0.3 code freeze): a row's cells beyond the header's count are shown, not dropped. */
    @Test
    fun aRowsCellsBeyondTheHeaderAreShown() {
        open("security_cells.md", "# FR-110\n\n| A | B |\n|---|---|\n| a | b | extranote |\n| c | d |\n")
        assertTrue(rule.onAllNodes(documentText("extranote")).fetchSemanticsNodes().isNotEmpty())
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
