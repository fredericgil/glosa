// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.app.LocaleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import java.util.Locale

/**
 * FR-98: the language's own name ("English", "Español") for the first of Glosa's chosen languages, in
 * every interface language; null when none is chosen (System default). [languageTags] are BCP 47 tags.
 */
fun languageName(languageTags: List<String>): String? {
    val tag = languageTags.firstOrNull { it.isNotBlank() } ?: return null
    val locale = Locale.forLanguageTag(tag)
    return locale.getDisplayLanguage(locale).ifBlank { tag }.replaceFirstChar { it.titlecase(locale) }
}

/**
 * FR-97 to FR-101 (docs/spec.md §2.11, §7 "Language"): Glosa's language is Android's per-app language
 * (Android 13 and later, the languages of `res/xml/locales_config.xml`), chosen in Android's screen.
 * Glosa only shows it and opens that screen; Android keeps it and recreates the screens when it changes.
 */
object LanguageScreen {
    /**
     * FR-97, FR-99: the request for Android's language screen for this app, or null where the phone runs
     * Android 8 to 12 or nothing answers it (the manifest's `<queries>` lets Android tell).
     */
    fun intent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        val intent = Intent(AndroidSettings.ACTION_APP_LOCALE_SETTINGS, Uri.fromParts("package", context.packageName, null))
        val flags = PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
        return intent.takeIf { context.packageManager.resolveActivity(it, flags) != null }
    }

    /** FR-98: the BCP 47 tags of the languages chosen for Glosa; empty when none is chosen or before Android 13. */
    fun chosen(context: Context): List<String> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return emptyList()
        val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
        return (0 until locales.size()).map { locales[it].toLanguageTag() }
    }
}
