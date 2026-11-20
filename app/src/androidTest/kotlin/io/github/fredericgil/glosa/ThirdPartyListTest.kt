// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.test.assertTrue
import org.json.JSONArray
import org.junit.Test
import org.junit.runner.RunWith

/**
 * docs/v0.2_spec.md FR-37: the third-party list holds every library of the dependency report
 * bundled in the APK and every hand-added entry, each with a name, a version and a licence.
 */
@RunWith(AndroidJUnit4::class)
class ThirdPartyListTest {
    private val report = InstrumentationRegistry.getInstrumentation().targetContext.assets
        .open(ThirdParty.REPORT_ASSET).bufferedReader().use { it.readText() }

    @Test
    fun theListHoldsEveryLibraryAndEveryHandAddedEntry() {
        val list = ThirdParty.parse(report)
        val array = JSONArray(report)
        assertTrue(array.length() > 10, "the report lists ${array.length()} libraries")
        val missing = (0 until array.length()).map { array.getJSONObject(it) }
            .map { o -> o.optString("name").ifBlank { o.getString("artifactId") } to o.getString("version") }
            .filter { (name, version) -> list.none { it.name == name && it.version == version } }
        assertTrue(missing.isEmpty(), "not in the list: $missing")
        assertTrue(list.containsAll(ThirdParty.HAND_ADDED), "a hand-added entry is missing")
        assertTrue(list.size == array.length() + ThirdParty.HAND_ADDED.size, "the list has ${list.size} entries")
    }

    @Test
    fun everyEntryHasANameAVersionAndALicence() {
        val incomplete = ThirdParty.parse(report).filter { it.name.isBlank() || it.version.isBlank() || it.licence == "?" }
        assertTrue(incomplete.isEmpty(), "incomplete entries: $incomplete")
    }
}
