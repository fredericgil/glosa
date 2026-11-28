// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.Intent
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
 * v0.1 FR-01: a document that another app opens with Glosa is shown at once, also while a page such as
 * Settings or a licence is open on top. Found in the v0.2.0 verification: it opened behind the page.
 */
@RunWith(AndroidJUnit4::class)
class OpenOverPageTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val model by lazy { ViewModelProvider(rule.activity)[AppViewModel::class.java] }

    @Test
    fun aDocumentOpenedFromAnotherAppClosesThePagesOnTop() {
        rule.waitUntil(10_000) { model.screen is Screen.Home }
        rule.runOnUiThread {
            model.openPage(Page.About)
            model.openPage(Page.ThirdParty)
        }
        val file = File(File(rule.activity.cacheDir, "exports").apply { mkdirs() }, "over_page.md")
            .apply { writeText("# Over a page\n\nShown at once.\n") }
        val uri = FileProvider.getUriForFile(rule.activity, rule.activity.packageName + ".files", file)
        rule.runOnUiThread { model.handleIntent(Intent(Intent.ACTION_VIEW, uri)) }

        rule.waitUntil(10_000) { model.screen is Screen.Document }
        assertTrue(model.pages.isEmpty(), "pages still open: ${model.pages}")
        rule.waitUntil(10_000) {
            rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText) and hasText("Shown at once."))
                .fetchSemanticsNodes().isNotEmpty()
        }
        file.delete()
    }

    @After
    fun removeDocument() {
        rule.runOnUiThread { model.back() }
        rule.waitUntil(10_000) { model.screen is Screen.Home }
        rule.runOnUiThread { (model.screen as Screen.Home).recents.filter { it.name == "over_page.md" }.forEach(model::removeRecent) }
        rule.waitForIdle()
    }
}
