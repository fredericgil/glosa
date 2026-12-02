// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import android.provider.Settings as AndroidSettings
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** docs/spec.md FR-97 to FR-99: the Language section of Settings (Android 13 and later). */
@RunWith(AndroidJUnit4::class)
class LanguageTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private val app: Context = ApplicationProvider.getApplicationContext()

    private fun chooseLanguage(tags: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            app.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags(tags)
        }
    }

    @After
    fun backToSystemDefault() = chooseLanguage("")

    /** Opens Settings and returns the Language row's TalkBack label and the label it should have, or nulls without the row. */
    private fun languageRow(): Pair<String?, String> {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var action = ""
            var systemDefault = ""
            scenario.onActivity {
                action = it.getString(R.string.language_action)
                systemDefault = it.getString(R.string.language_label, it.getString(R.string.language_system))
                ViewModelProvider(it)[AppViewModel::class.java].openPage(Page.Settings)
            }
            rule.waitForIdle()
            val row = SemanticsMatcher("the Language row") { it.config.getOrNull(SemanticsActions.OnClick)?.label == action }
            val label = rule.onAllNodes(row).fetchSemanticsNodes().singleOrNull()
                ?.config?.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
            return label to systemDefault
        }
    }

    @Test
    fun languageSectionOnlyFromAndroid13() {
        val (label, _) = languageRow()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            assertNotNull(LanguageScreen.intent(app))
            assertNotNull(label, "no Language row on API ${Build.VERSION.SDK_INT}")
        } else {
            assertNull(LanguageScreen.intent(app))
            assertNull(label, "a Language row on API ${Build.VERSION.SDK_INT}")
        }
    }

    @Test
    fun theRequestNamesTheActionAndGlosa() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        val intent = assertNotNull(LanguageScreen.intent(app))
        assertEquals(AndroidSettings.ACTION_APP_LOCALE_SETTINGS, intent.action)
        assertEquals("package", intent.data?.scheme)
        assertEquals(app.packageName, intent.data?.schemeSpecificPart)
    }

    @Test
    fun theRowShowsTheCurrentLanguage() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        chooseLanguage("")
        val (none, systemDefault) = languageRow()
        assertEquals(systemDefault, none)
        chooseLanguage("en")
        assertEquals("Language: English", languageRow().first)
        chooseLanguage("es")
        assertEquals("Idioma: Español", languageRow().first)
    }
}
