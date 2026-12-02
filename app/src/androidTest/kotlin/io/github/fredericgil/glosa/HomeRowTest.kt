// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.net.Uri
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** docs/spec.md FR-77: each recent document's ⋮ button is labelled with the document's name. */
@RunWith(AndroidJUnit4::class)
class HomeRowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun eachRowMenuNamesItsDocument() {
        val model = ViewModelProvider(rule.activity)[AppViewModel::class.java]
        val names = listOf("fr77_first.md", "fr77_second.md")
        for (name in names) {
            val file = File(rule.activity.cacheDir, name).apply { writeText("# $name\n\nText.\n") }
            rule.runOnUiThread { model.open(Uri.fromFile(file)) }
            rule.waitUntil(10_000) { (model.screen as? Screen.Document)?.name == name }
            rule.runOnUiThread { model.back() }
            rule.waitUntil(10_000) { model.screen is Screen.Home }
        }
        try {
            // Home reads the list of recent documents from storage after it shows.
            rule.waitUntil(10_000) { (model.screen as? Screen.Home)?.recents?.count { it.name in names } == 2 }
            val recents = (model.screen as Screen.Home).recents.filter { it.name in names }
            assertTrue(recents.size == 2, "recents: ${recents.map { it.name }}")
            for (recent in recents) {
                val label = rule.activity.getString(R.string.action_more_for, recent.name)
                rule.onNode(hasContentDescription(label) and hasClickAction()).assertExists()
            }
        } finally {
            rule.runOnUiThread { (model.screen as Screen.Home).recents.filter { it.name in names }.forEach(model::removeRecent) }
        }
    }
}
