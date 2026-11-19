// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.content.SharedPreferences
import androidx.core.content.edit

/** FR-31: the theme choice and its stored key (docs/v0.2_spec.md §3.1). */
enum class ThemeChoice(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeChoice = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

/** The minimal storage the settings need, so they can be tested without Android. */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}

/** FR-31: theme and document text size, kept in the app's private storage. Unknown values fall back to the default. */
class Settings(private val store: KeyValueStore) {
    var theme: ThemeChoice
        get() = ThemeChoice.fromKey(store.getString(KEY_THEME))
        set(value) = store.putString(KEY_THEME, value.key)

    var textScale: Float
        get() = parseScale(store.getString(KEY_TEXT_SCALE))
        set(value) = store.putString(KEY_TEXT_SCALE, parseScale(value.toString()).toString())

    companion object {
        const val KEY_THEME = "theme"
        const val KEY_TEXT_SCALE = "text_scale"
        val TEXT_SCALES = listOf(0.85f, 1.0f, 1.15f, 1.3f, 1.5f)
        const val DEFAULT_TEXT_SCALE = 1.0f

        fun parseScale(value: String?): Float =
            value?.toFloatOrNull()?.let { v -> TEXT_SCALES.firstOrNull { it == v } } ?: DEFAULT_TEXT_SCALE
    }
}

class PreferencesStore(private val prefs: SharedPreferences) : KeyValueStore {
    override fun getString(key: String): String? = try {
        prefs.getString(key, null)
    } catch (_: ClassCastException) {
        null
    }

    override fun putString(key: String, value: String) {
        prefs.edit { putString(key, value) }
    }
}
