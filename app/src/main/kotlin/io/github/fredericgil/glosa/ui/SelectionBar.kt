// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import io.github.fredericgil.glosa.R
import io.github.fredericgil.glosa.anchoring.SelectionSummary

/** §5: TalkBack reads the top bar (0), then the selection bar, then the document. */
internal const val SELECTION_BAR_TRAVERSAL = 1f
internal const val DOCUMENT_TRAVERSAL = 2f

/**
 * The selection bar (FR-84, FR-85, FR-90; docs/spec.md §5): at the bottom of the document screen,
 * above the system navigation bar, while text is selected. On the left the selection's source lines
 * (SB1, SB2), on the right Comment; when the selection is too long, Comment is disabled and M2 shows
 * under them in the error colour.
 */
@Composable
internal fun SelectionBar(summary: SelectionSummary, onComment: () -> Unit) {
    val spoken = if (summary.line == summary.endLine) stringResource(R.string.selection_line, summary.line)
    else stringResource(R.string.selection_lines, summary.line, summary.endLine)
    // §7, "Colours": surfaceContainer itself, not a tonal elevation, so its contrast pairs can be tested (NFR-28).
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 6.dp,
        modifier = Modifier.semantics {
            isTraversalGroup = true
            traversalIndex = SELECTION_BAR_TRAVERSAL
        },
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Weighted, so the button keeps its whole label and the line range wraps at large font sizes (§5).
                Text(
                    lineRange(summary.line, summary.endLine),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f).padding(end = 8.dp).semantics { contentDescription = spoken },
                )
                // FR-85: disabled, not hidden, while the selection is too long.
                Button(onClick = onComment, enabled = !summary.tooLong) { Text(stringResource(R.string.action_comment)) }
            }
            // FR-85: M2 under the line range and the button. The live region stays while the bar is shown
            // and M2 comes and goes inside it, so TalkBack reads M2 once, when the selection passes the limit.
            Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                if (summary.tooLong) {
                    Text(
                        stringResource(R.string.msg_m2),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

/** SB1 or SB2: a source line, or a range of lines (also the comment list's line label, FR-17). */
@Composable
internal fun lineRange(line: Int, endLine: Int): String =
    if (line == endLine) stringResource(R.string.anchor_line, line)
    else stringResource(R.string.anchor_lines, line, endLine)
