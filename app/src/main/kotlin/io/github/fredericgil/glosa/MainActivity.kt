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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.fredericgil.glosa.ui.DocumentScreen
import io.github.fredericgil.glosa.ui.GlosaTheme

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

/** MIME types accepted by the picker; the content is checked when decoded (FR-03). */
private val PICKER_TYPES = arrayOf("text/*", "application/octet-stream")

@Composable
private fun App(model: AppViewModel) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.open(uri)
    }
    when (val s = model.screen) {
        Screen.Home -> HomeScreen(onOpen = { picker.launch(PICKER_TYPES) }, onSample = model::openSample)
        Screen.Loading -> Centered { CircularProgressIndicator() }
        is Screen.Error -> {
            BackHandler(onBack = model::back)
            Centered {
                Text(stringResource(s.message), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
                Button(onClick = model::back) { Text(stringResource(R.string.action_back)) }
            }
        }
        is Screen.Document -> {
            BackHandler(onBack = model::back)
            DocumentScreen(s, onBack = model::back)
        }
    }
}

@Composable
private fun HomeScreen(onOpen: () -> Unit, onSample: (String) -> Unit) {
    Centered {
        Text(stringResource(R.string.home_empty), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onOpen) { Text(stringResource(R.string.action_open)) }
        OutlinedButton(onClick = { onSample("anchor_fixture.md") }) { Text(stringResource(R.string.action_open_sample)) }
        OutlinedButton(onClick = { onSample("perf_40k.md") }) { Text(stringResource(R.string.action_open_perf)) }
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
