// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import kotlin.test.Test
import kotlin.test.assertEquals

/** docs/v0.2_spec.md FR-31 and §3.1: defaults, round trip, unknown values. */
class SettingsTest {
    private class MapStore(val map: MutableMap<String, String> = mutableMapOf()) : KeyValueStore {
        override fun getString(key: String) = map[key]
        override fun putString(key: String, value: String) { map[key] = value }
    }

    @Test
    fun defaultsAreSystemThemeAndHundredPercent() {
        val s = Settings(MapStore())
        assertEquals(ThemeChoice.SYSTEM, s.theme)
        assertEquals(1.0f, s.textScale)
    }

    @Test
    fun everyValueSurvivesARoundTrip() {
        val store = MapStore()
        for (t in ThemeChoice.entries) {
            Settings(store).theme = t
            assertEquals(t, Settings(store).theme)
        }
        for (scale in Settings.TEXT_SCALES) {
            Settings(store).textScale = scale
            assertEquals(scale, Settings(store).textScale)
        }
        assertEquals(mapOf("theme" to "dark", "text_scale" to "1.5"), store.map)
    }

    @Test
    fun unknownOrUnreadableValuesFallBackToTheDefault() {
        val s = Settings(MapStore(mutableMapOf("theme" to "sepia", "text_scale" to "2.0")))
        assertEquals(ThemeChoice.SYSTEM, s.theme)
        assertEquals(1.0f, s.textScale)
        assertEquals(1.0f, Settings(MapStore(mutableMapOf("text_scale" to "big"))).textScale)
    }
}
