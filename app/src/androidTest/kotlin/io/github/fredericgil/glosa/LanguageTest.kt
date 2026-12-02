// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.LocaleManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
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
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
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

    /** Security review of v0.3, finding 6: the debug build's `StubLocaleSettings` answers the same request, and is never chosen. */
    @Test
    fun onlyASystemAppAnswersTheRequest() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        val intent = assertNotNull(LanguageScreen.intent(app))
        val any = Intent(intent).setPackage(null)
        val answering = app.packageManager.queryIntentActivities(any, PackageManager.ResolveInfoFlags.of(0)).map { it.activityInfo.packageName }
        assertTrue(app.packageName in answering, "the stub does not answer the request: $answering")
        val target = assertNotNull(intent.`package`)
        assertNotEquals(app.packageName, target)
        val info = app.packageManager.getApplicationInfo(target, PackageManager.ApplicationInfoFlags.of(0))
        assertTrue((info.flags and ApplicationInfo.FLAG_SYSTEM) != 0, "$target is not a system app")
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
