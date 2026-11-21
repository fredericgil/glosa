// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.Intent
import android.os.SystemClock
import android.util.Log
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/v0.2_spec.md NFR-25: each made-up hostile document, between 1,000,000 and 1,048,576 bytes,
 * opened from a content URI as "Open with" does, shows its first screen of rendered text or an
 * error message within 10 seconds, without a crash. Each document starts with a title line, so the
 * first screen has text to look for; the hostile part starts on line 3. FR-66: the documents that
 * break a display limit give that limit's message.
 */
@RunWith(AndroidJUnit4::class)
class HostileDocumentsTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }

    private fun document(n: Int, body: (StringBuilder) -> Unit): String {
        val s = StringBuilder("Hostile document $n ${System.nanoTime()}\n\n")
        body(s)
        check(s.length in MIN..MAX) { "document $n has ${s.length} bytes" }
        return s.toString()
    }

    private fun StringBuilder.repeatUntilFull(next: (Int) -> String) {
        var i = 0
        while (length < MIN) append(next(i++))
    }

    /** [message] is the expected message, or null when the document must be shown. */
    private fun opensWithinTenSeconds(n: Int, content: String, message: String?) {
        val title = content.substringBefore('\n')
        val file = File(File(rule.activity.cacheDir, "exports").apply { mkdirs() }, "hostile_$n.md").apply { writeText(content) }
        val uri = FileProvider.getUriForFile(rule.activity, rule.activity.packageName + ".files", file)
        val start = SystemClock.elapsedRealtime()
        rule.runOnUiThread { model.handleIntent(Intent(Intent.ACTION_VIEW, uri)) }
        rule.waitUntil(TIMEOUT) {
            val matcher = if (message == null) {
                SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText) and hasText(title, substring = true)
            } else {
                hasText(message)
            }
            rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
        val elapsed = SystemClock.elapsedRealtime() - start
        Log.i("HostileDocumentsTest", "document $n: $elapsed ms")
        assertTrue(elapsed <= TIMEOUT, "document $n took $elapsed ms")
        assertTrue(!rule.activity.isFinishing, "document $n closed the app")
        file.delete()
    }

    @After
    fun removeDocuments() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(TIMEOUT) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.filter { it.name.startsWith("hostile_") }.forEach(model::removeRecent) }
        rule.waitForIdle()
    }

    private fun message(id: Int, vararg args: Any) = rule.activity.getString(id, *args)

    // commonmark-java caps block quote nesting, so the rest of the line is one run without spaces.
    @Test
    fun deepBlockQuotes() = opensWithinTenSeconds(1, document(1) { it.repeatUntilFull { ">" } }, message(R.string.msg_m8, 3))

    @Test
    fun deepLists() = opensWithinTenSeconds(2, document(2) { it.repeatUntilFull { i -> " ".repeat(2 * i) + "- a\n" } }, null)

    // About 500,000 cells: more than 100,000 texts, the first limit checked.
    @Test
    fun wideTable() = opensWithinTenSeconds(
        3,
        document(3) {
            it.append("|").append("h|".repeat(200)).append('\n').append("|").append("-|".repeat(200)).append('\n')
            it.repeatUntilFull { "|" + "x|".repeat(200) + "\n" }
        },
        message(R.string.msg_m11),
    )

    @Test
    fun oneLineWithoutSpaces() = opensWithinTenSeconds(4, document(4) { it.repeatUntilFull { "a" } }, message(R.string.msg_m8, 3))

    @Test
    fun manyLinks() = opensWithinTenSeconds(
        5,
        document(5) { it.repeatUntilFull { i -> "[link](https://example.com/$i) " } },
        message(R.string.msg_m9, 3),
    )

    @Test
    fun unclosedBracketsAndEmphasis() = opensWithinTenSeconds(6, document(6) { it.repeatUntilFull { "[*" } }, message(R.string.msg_m8, 3))

    @Test
    fun manyBlocks() = opensWithinTenSeconds(7, document(7) { it.repeatUntilFull { "a\n\n" } }, message(R.string.msg_m11))

    private companion object {
        const val MIN = 1_000_000
        const val MAX = 1_048_576
        const val TIMEOUT = 10_000L
    }
}
