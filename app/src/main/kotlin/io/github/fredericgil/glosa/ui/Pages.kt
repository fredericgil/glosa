// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.fredericgil.glosa.Library
import io.github.fredericgil.glosa.R
import io.github.fredericgil.glosa.Settings
import io.github.fredericgil.glosa.ThemeChoice
import io.github.fredericgil.glosa.ThirdParty
import java.text.NumberFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Page(title: String, onBack: () -> Unit, content: @Composable (PaddingValues) -> Unit) {
    Scaffold(topBar = { TopAppBar(navigationIcon = { BackButton(onBack) }, title = { Text(title) }) }) { padding ->
        content(padding)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp).semantics { heading() },
    )
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp))
    }
}

/** FR-98: the Language row's value: the language's own name, or null for System default. */
data class LanguageValue(val name: String?)

/**
 * US-09, US-10, FR-31: theme and document text size, applied at once. US-20, FR-97: a Language section,
 * last, only when [language] is not null (Android 13 and later, with Android's language screen).
 */
@Composable
fun SettingsPage(
    theme: ThemeChoice,
    textScale: Float,
    language: LanguageValue?,
    onTheme: (ThemeChoice) -> Unit,
    onTextScale: (Float) -> Unit,
    onLanguage: () -> Unit,
    onBack: () -> Unit,
) {
    Page(stringResource(R.string.settings), onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            SectionTitle(stringResource(R.string.theme))
            Column(Modifier.selectableGroup()) {
                listOf(
                    ThemeChoice.SYSTEM to R.string.theme_system,
                    ThemeChoice.LIGHT to R.string.theme_light,
                    ThemeChoice.DARK to R.string.theme_dark,
                ).forEach { (choice, label) -> RadioRow(stringResource(label), theme == choice) { onTheme(choice) } }
            }
            SectionTitle(stringResource(R.string.text_size))
            Text(
                stringResource(R.string.text_preview),
                style = MaterialTheme.typography.bodyLarge.scaledBy(textScale),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            val percent = NumberFormat.getPercentInstance()
            Column(Modifier.selectableGroup()) {
                Settings.TEXT_SCALES.forEach { scale ->
                    RadioRow(percent.format(scale.toDouble()), textScale == scale) { onTextScale(scale) }
                }
            }
            if (language != null) {
                SectionTitle(stringResource(R.string.language))
                LanguageRow(language, onLanguage)
            }
        }
    }
}

/**
 * FR-98, FR-99 (docs/spec.md §5, Settings): the current language, LA1 and the `open_in_new` icon; a tap
 * opens Android's screen. TalkBack reads "Language: <value>" with the action LA1 names; the icon has no label.
 */
@Composable
private fun LanguageRow(value: LanguageValue, onClick: () -> Unit) {
    val current = value.name ?: stringResource(R.string.language_system)
    val description = stringResource(R.string.language_label, current)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 72.dp)
            .clickable(onClickLabel = stringResource(R.string.language_action), role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).clearAndSetSemantics {}) {
            Text(current, style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.language_la1),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            painterResource(R.drawable.ic_open_in_new),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

/** US-11, FR-34: what Glosa is, its licence and where its source is. */
@Composable
fun AboutPage(
    versionName: String,
    versionCode: Long,
    onLicence: () -> Unit,
    onThirdParty: () -> Unit,
    onLink: (String) -> Unit,
    onBack: () -> Unit,
) {
    Page(stringResource(R.string.about), onBack) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).navigationBarsPadding(),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.version, versionName, versionCode), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.description_de1), style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.about_ab1), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.about_ab2), style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider()
            ActionRow(stringResource(R.string.view_licence), onLicence)
            ActionRow(stringResource(R.string.third_party), onThirdParty)
            ActionRow(stringResource(R.string.source_code)) { onLink(SOURCE_URL) }
            ActionRow(stringResource(R.string.report_problem)) { onLink("$SOURCE_URL/issues") }
        }
    }
}

/** FR-38: the repository address; its issues page is FR-55. */
const val SOURCE_URL = "https://github.com/fredericgil/glosa"

@Composable
private fun ActionRow(label: String, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
    )
}

/** FR-36, FR-54: a licence text bundled in the app, with an optional copyright notice above it. */
@Composable
fun LicencePage(title: String, notice: String?, asset: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val paragraphs by produceState(emptyList<String>(), asset) {
        value = withContext(Dispatchers.IO) {
            context.assets.open(asset).bufferedReader().use { it.readText() }
                .split(Regex("\n\\s*\n")).map { it.trim() }.filter { it.isNotEmpty() }
        }
    }
    Page(title, onBack) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.navigationBarsPadding(),
        ) {
            if (!notice.isNullOrBlank()) item { Text(notice, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold) }
            items(paragraphs) { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

/** FR-37: every library in the APK with its version and licence; a row opens its notice and licence text (FR-54). */
@Composable
fun ThirdPartyPage(onOpen: (Library) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val libraries by produceState(emptyList<Library>()) {
        value = withContext(Dispatchers.IO) {
            ThirdParty.parse(context.assets.open(ThirdParty.REPORT_ASSET).bufferedReader().use { it.readText() })
        }
    }
    Page(stringResource(R.string.third_party), onBack) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = 32.dp),
            modifier = Modifier.navigationBarsPadding(),
        ) {
            items(libraries) { lib ->
                Column(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button) { onOpen(lib) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Text(lib.name, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "${lib.version} · ${lib.licence}", // ui-literal-ok: data, not words
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider()
            }
        }
    }
}
