// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.fredericgil.glosa.anchoring.Recent
import io.github.fredericgil.glosa.ui.DocumentScreen
import io.github.fredericgil.glosa.ui.GlosaTheme
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    private val model: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) model.handleIntent(intent)
        setContent { GlosaTheme { App(model) } }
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
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.open(uri)
    }
    when (val s = model.screen) {
        is Screen.Home -> HomeScreen(
            recents = s.recents,
            onOpen = { picker.launch(PICKER_TYPES) },
            onOpenRecent = model::openRecent,
            onRemove = model::removeRecent,
        )
        Screen.Loading -> Centered {
            val label = stringResource(R.string.loading)
            CircularProgressIndicator(Modifier.semantics { contentDescription = label })
        }
        is Screen.Error -> {
            BackHandler(onBack = model::back)
            Centered {
                Text(stringResource(s.message), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
                Button(onClick = model::back) { Text(stringResource(R.string.action_back)) }
            }
        }
        is Screen.Document -> {
            BackHandler(onBack = model::back)
            DocumentScreen(s, model)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    recents: List<Recent>,
    onOpen: () -> Unit,
    onOpenRecent: (Recent) -> Unit,
    onRemove: (Recent) -> Unit,
) {
    var removing by remember { mutableStateOf<Recent?>(null) }
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onOpen) { Text(stringResource(R.string.action_open)) }
        },
    ) { padding ->
        if (recents.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.home_empty), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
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
        TextButton(onClick = onRemove) { Text(stringResource(R.string.action_remove)) }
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
