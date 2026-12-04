// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.fredericgil.glosa.anchoring.Recent
import io.github.fredericgil.glosa.markdown.LinkTarget
import io.github.fredericgil.glosa.ui.AboutPage
import io.github.fredericgil.glosa.ui.DocumentScreen
import io.github.fredericgil.glosa.ui.GlosaTheme
import io.github.fredericgil.glosa.ui.LanguageValue
import io.github.fredericgil.glosa.ui.LicencePage
import io.github.fredericgil.glosa.ui.MenuItem
import io.github.fredericgil.glosa.ui.OverflowMenu
import io.github.fredericgil.glosa.ui.SettingsPage
import io.github.fredericgil.glosa.ui.ThirdPartyPage
import io.github.fredericgil.glosa.ui.appMenuItems
import io.github.fredericgil.glosa.ui.isDark
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val model: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) model.handleIntent(intent)
        setContent {
            val dark = isDark(model.theme)
            // FR-32: the system bar icons follow the app's theme, not only the phone's.
            DisposableEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose {}
            }
            GlosaTheme(dark = dark, textScale = model.textScale) { App(model) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        model.handleIntent(intent)
    }
}

/** MIME types offered to the picker; the content is checked when decoded (FR-03). */
private val PICKER_TYPES = arrayOf("text/*", "application/octet-stream")

@Composable
private fun App(model: AppViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var pendingLink by remember { mutableStateOf<PendingLink?>(null) }
    val m6 = stringResource(R.string.msg_m6)
    val m7 = stringResource(R.string.msg_m7)
    val m15 = stringResource(R.string.msg_m15)

    // FR-11: dialog D4; FR-43: with "Show comments" when the link lies in a commented passage.
    fun confirmLink(target: LinkTarget.Open, showComments: (() -> Unit)?) {
        pendingLink = PendingLink(target, showComments)
    }

    // FR-11, FR-41: only absolute web and email addresses get as far as dialog D4 (About's links).
    fun onLink(destination: String) {
        when (val tap = documentTap(selectionAtDown = false, link = destination, comments = emptyList())) {
            is DocumentTap.Confirm -> confirmLink(tap.target, null)
            DocumentTap.Refused -> scope.launch { snackbar.showSnackbar(m6) }
            else -> Unit
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.open(uri)
    }
    val menu = appMenuItems(onSettings = { model.openPage(Page.Settings) }, onAbout = { model.openPage(Page.About) })
    val covered = model.pages.isNotEmpty()

    Box(Modifier.fillMaxSize()) {
        // The screen stays composed under the pages, so a document keeps its scroll position and sheets.
        Box(if (covered) Modifier.fillMaxSize().clearAndSetSemantics {} else Modifier.fillMaxSize()) {
            when (val s = model.screen) {
                is Screen.Home -> HomeScreen(
                    recents = s.recents,
                    menu = menu,
                    onOpen = { picker.launch(PICKER_TYPES) },
                    onOpenRecent = model::openRecent,
                    onRemove = model::removeRecent,
                )
                is Screen.Loading -> {
                    // FR-73: Back on the loading screen cancels the open, as Cancel does.
                    BackHandler(onBack = model::cancelOpen)
                    LoadingScreen(slow = s.slow, onCancel = model::cancelOpen)
                }
                is Screen.Error -> {
                    BackHandler(onBack = model::back)
                    Centered {
                        // FR-66: messages M8 to M10 name the line where the file breaks a display limit.
                        val message = s.line?.let { stringResource(s.message, it) } ?: stringResource(s.message)
                        Text(message, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
                        Button(onClick = model::back) { Text(stringResource(R.string.action_back)) }
                    }
                }
                is Screen.Document -> {
                    BackHandler(onBack = model::back)
                    DocumentScreen(s, model, snackbar, menu, onLink = ::confirmLink)
                }
            }
        }

        model.pages.lastOrNull()?.let { page ->
            BackHandler(onBack = model::closePage)
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                when (page) {
                    Page.Settings -> {
                        // FR-97, FR-98: read again whenever Glosa comes back, as Android's screen may have
                        // changed it (FR-101: Android also recreates the screens, and Settings stays open).
                        var language by remember { mutableStateOf(languageValue(context)) }
                        LifecycleResumeEffect(Unit) {
                            language = languageValue(context)
                            onPauseOrDispose {}
                        }
                        SettingsPage(
                            theme = model.theme,
                            textScale = model.textScale,
                            language = language,
                            onTheme = model::changeTheme,
                            onTextScale = model::changeTextScale,
                            onLanguage = {
                                // FR-99; FR-100: any error from starting Android's screen gives M15.
                                try {
                                    context.startActivity(LanguageScreen.intent(context) ?: throw ActivityNotFoundException())
                                } catch (_: Exception) {
                                    scope.launch { snackbar.showSnackbar(m15) }
                                }
                            },
                            onBack = model::closePage,
                        )
                    }
                    Page.About -> {
                        val gpl = stringResource(R.string.gpl_title)
                        AboutPage(
                            versionName = model.versionName,
                            versionCode = model.versionCode,
                            onLicence = { model.openPage(Page.Licence(gpl, null, "licences/GPL-3.0.txt")) },
                            onThirdParty = { model.openPage(Page.ThirdParty) },
                            onLink = ::onLink,
                            onBack = model::closePage,
                        )
                    }
                    Page.ThirdParty -> ThirdPartyPage(
                        onOpen = { lib -> model.openPage(Page.Licence(lib.name, lib.notice, "licences/${lib.licence}.txt")) },
                        onBack = model::closePage,
                    )
                    is Page.Licence -> LicencePage(page.title, page.notice, page.asset, model::closePage)
                }
            }
        }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().imePadding().padding(bottom = 72.dp))
    }

    pendingLink?.let { pending ->
        val link = pending.target
        // Dialog D4: the address as it will be opened, never shortened.
        AlertDialog(
            onDismissRequest = { pendingLink = null },
            title = { Text(stringResource(R.string.dialog_d4)) },
            text = {
                // The dialog gives its text the room left by the title and the buttons, and it scrolls
                // there, so at the largest sizes the address still shows below the warnings (NFR-26).
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    // FR-51: an address with a user part before the host names the site it really goes to.
                    link.realHost?.let { host ->
                        Text(
                            stringResource(R.string.warning_w1, host),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                    // FR-64: hidden characters, shown as codes in the address below (FR-49).
                    if (link.hidden) {
                        Text(
                            stringResource(R.string.warning_w2),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                    }
                    Text(link.shown, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingLink = null
                    // FR-11: only apps that can browse. FR-42: none installed, or Android fails to start it.
                    val intent = Intent(Intent.ACTION_VIEW, link.uri.toUri()).addCategory(Intent.CATEGORY_BROWSABLE)
                    try {
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        scope.launch { snackbar.showSnackbar(m7) }
                    }
                }) { Text(stringResource(R.string.action_open_link)) }
            },
            // Show comments and Cancel stay together, as v0.2.0's Row kept them: beside Open while all
            // three fit, otherwise on the line below it (NFR-38). The group wraps instead of squeezing,
            // so a button that does not fit moves to a line of its own (NFR-26), with no space between
            // the lines, as in the dialog's own button row.
            dismissButton = {
                FlowRow(horizontalArrangement = Arrangement.End) {
                    // FR-43: the comments of the passage the link lies in.
                    pending.showComments?.let { show ->
                        TextButton(onClick = {
                            pendingLink = null
                            show()
                        }) { Text(stringResource(R.string.action_show_comments)) }
                    }
                    TextButton(onClick = { pendingLink = null }) { Text(stringResource(R.string.action_cancel)) }
                }
            },
        )
    }
}

/** FR-97, FR-98: the Language row's value, or null where Settings has no Language section. */
private fun languageValue(context: Context): LanguageValue? =
    LanguageScreen.intent(context)?.let { LanguageValue(languageName(LanguageScreen.chosen(context))) }

/** A link waiting in dialog D4, with the comments action when it lies in a highlighted passage (FR-43). */
private class PendingLink(val target: LinkTarget.Open, val showComments: (() -> Unit)?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    recents: List<Recent>,
    menu: List<MenuItem>,
    onOpen: () -> Unit,
    onOpenRecent: (Recent) -> Unit,
    onRemove: (Recent) -> Unit,
) {
    var removing by remember { mutableStateOf<Recent?>(null) }
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }, actions = { OverflowMenu(menu) }) },
        floatingActionButton = {
            if (recents.isNotEmpty()) {
                ExtendedFloatingActionButton(onClick = onOpen) { Text(stringResource(R.string.action_open)) }
            }
        },
    ) { padding ->
        if (recents.isEmpty()) {
            // FR-39: the three steps above the Open file button.
            Box(Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
                Column(Modifier.widthIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (step in listOf(R.string.step_st1, R.string.step_st2, R.string.step_st3)) {
                        Text(stringResource(step), style = MaterialTheme.typography.bodyLarge)
                    }
                    Button(onClick = onOpen, modifier = Modifier.padding(top = 12.dp).align(Alignment.CenterHorizontally)) {
                        Text(stringResource(R.string.action_open))
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = 96.dp)) {
                items(recents, key = { it.sha256 }) { recent ->
                    RecentRow(recent, onClick = { onOpenRecent(recent) }, onRemove = { removing = recent })
                    HorizontalDivider()
                }
            }
        }
    }
    removing?.let { recent ->
        AlertDialog(
            onDismissRequest = { removing = null },
            text = { Text(pluralStringResource(R.plurals.dialog_d3, recent.comments, recent.comments)) },
            confirmButton = {
                TextButton(onClick = { onRemove(recent); removing = null }) { Text(stringResource(R.string.action_remove)) }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
private fun RecentRow(recent: Recent, onClick: () -> Unit, onRemove: () -> Unit) {
    val date = remember(recent.openedAtMs) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(recent.openedAtMs))
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(onClick = onClick).padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(recent.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                date + " · " + pluralStringResource(R.plurals.comment_count, recent.comments, recent.comments),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // FR-40: Remove sits in the row's menu. FR-77: its label names the document (the cleaned name, NFR-35).
        OverflowMenu(listOf(MenuItem(stringResource(R.string.action_remove), onRemove)), stringResource(R.string.action_more_for, recent.name))
    }
}

/**
 * FR-71 to FR-73 (docs/spec.md §5, "Loading screen"): the progress indicator, with no TalkBack label;
 * LD1, or LD2 once the file is slow (FR-72), as a polite live region; and Cancel, which needs no
 * confirmation. TalkBack reads the text, then Cancel. At large font scales the content scrolls.
 */
@Composable
private fun LoadingScreen(slow: Boolean, onCancel: () -> Unit) {
    Scaffold { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            ) {
                CircularProgressIndicator(Modifier.clearAndSetSemantics {})
                Text(
                    stringResource(if (slow) R.string.loading_ld2 else R.string.loading),
                    modifier = Modifier.widthIn(max = 480.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Button(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
            }
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) {
    Scaffold { padding ->
        Box(Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                content()
            }
        }
    }
}
