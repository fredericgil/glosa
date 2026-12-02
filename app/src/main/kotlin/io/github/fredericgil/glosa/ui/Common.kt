// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import io.github.fredericgil.glosa.R

/** NFR-22: the standard back icon, labelled for TalkBack. */
@Composable
fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.action_back))
    }
}

/** A menu item for [OverflowMenu]. */
class MenuItem(val label: String, val onClick: () -> Unit)

/** NFR-22: the ⋮ button and its menu (FR-35, FR-40); TalkBack reads [label], "More options" by default (FR-77). */
@Composable
fun OverflowMenu(items: List<MenuItem>, label: String? = null) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(painterResource(R.drawable.ic_more_vert), contentDescription = label ?: stringResource(R.string.action_more))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (item in items) {
                DropdownMenuItem(text = { Text(item.label) }, onClick = { open = false; item.onClick() })
            }
        }
    }
}

/** FR-35: Settings and About, in the ⋮ menu of Home and Document. */
@Composable
fun appMenuItems(onSettings: () -> Unit, onAbout: () -> Unit): List<MenuItem> = listOf(
    MenuItem(stringResource(R.string.settings), onSettings),
    MenuItem(stringResource(R.string.about), onAbout),
)

/** FR-33: a document text style at the in-app text size; the system font scale applies on top through sp. */
fun TextStyle.scaledBy(scale: Float): TextStyle =
    if (scale == 1f) this else copy(fontSize = fontSize.scaled(scale), lineHeight = lineHeight.scaled(scale))

private fun TextUnit.scaled(scale: Float): TextUnit = if (this == TextUnit.Unspecified) this else this * scale

/** FR-10, FR-33: a table column's width in dp from its longest cell, scaled by both font scales. */
fun tableColumnWidth(longestChars: Int, fontScale: Float, textScale: Float): Float {
    val s = fontScale * textScale
    return ((longestChars * 9 + 24) * s).coerceIn(72f * s, 260f * s)
}

/** FR-08: a fade on each edge of a horizontally scrolling block while there is more to scroll that way. */
fun Modifier.edgeFade(state: ScrollState, color: Color, width: Dp = 24.dp): Modifier = drawWithContent {
    drawContent()
    val w = width.toPx().coerceAtMost(size.width / 2)
    if (state.canScrollBackward) {
        drawRect(Brush.horizontalGradient(listOf(color, Color.Transparent), startX = 0f, endX = w), size = Size(w, size.height))
    }
    if (state.canScrollForward) {
        drawRect(
            Brush.horizontalGradient(listOf(Color.Transparent, color), startX = size.width - w, endX = size.width),
            topLeft = Offset(size.width - w, 0f),
            size = Size(w, size.height),
        )
    }
}

/**
 * Two buttons side by side at equal widths while both labels fit on one line in half the width;
 * otherwise one above the other at full width, so that at the largest text sizes no label breaks
 * inside a word or is clipped (NFR-26; docs/spec.md §5, small screens and large fonts).
 */
@Composable
fun ButtonPair(modifier: Modifier = Modifier, spacing: Dp = 8.dp, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        check(measurables.size == 2) { "ButtonPair takes two buttons" }
        val gap = spacing.roundToPx()
        val width = constraints.maxWidth
        val half = (width - gap) / 2
        val sideBySide = constraints.hasBoundedWidth && measurables.all { it.maxIntrinsicWidth(Constraints.Infinity) <= half }
        if (sideBySide) {
            val placeables = measurables.map { it.measure(Constraints(minWidth = half, maxWidth = half, maxHeight = constraints.maxHeight)) }
            val height = placeables.maxOf { it.height }
            layout(width, height) {
                placeables[0].placeRelative(0, (height - placeables[0].height) / 2)
                placeables[1].placeRelative(half + gap, (height - placeables[1].height) / 2)
            }
        } else {
            val full = if (constraints.hasBoundedWidth) width else measurables.maxOf { it.maxIntrinsicWidth(Constraints.Infinity) }
            val placeables = measurables.map { it.measure(Constraints(minWidth = full, maxWidth = full)) }
            layout(full, placeables[0].height + gap + placeables[1].height) {
                placeables[0].placeRelative(0, 0)
                placeables[1].placeRelative(0, placeables[0].height + gap)
            }
        }
    }
}

/**
 * The height of the system navigation bar in the current window. Read it in the screen, outside a
 * Material 3 modal bottom sheet: inside, the sheet marks the insets as used without padding its
 * content, and its own window reports none, so `navigationBarsPadding()` there gives nothing (§5,
 * comment list; NFR-26).
 */
@Composable
fun navigationBarHeight(): Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
