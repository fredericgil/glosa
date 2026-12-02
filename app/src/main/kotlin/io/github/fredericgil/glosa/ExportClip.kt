// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.ClipData
import android.content.ClipDescription
import android.os.Build
import android.os.PersistableBundle

/**
 * FR-96: the export text for the clipboard, marked as sensitive, so that Android 13 and later hides it in
 * the clipboard preview (security audit F10 (c)). Before Android 13 the key has no constant; it is set
 * under its literal name, which Android 13 honours and earlier versions ignore.
 */
fun exportClip(text: String): ClipData = ClipData.newPlainText("Glosa", text).apply {
    val key = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) ClipDescription.EXTRA_IS_SENSITIVE else SENSITIVE_KEY
    description.extras = PersistableBundle().apply { putBoolean(key, true) }
}

/** The value of `ClipDescription.EXTRA_IS_SENSITIVE` (API 33), for older versions. */
private const val SENSITIVE_KEY = "android.content.extra.IS_SENSITIVE"
