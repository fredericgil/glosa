// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * docs/v0.2_spec.md FR-54: every library in the build's dependency report, and every hand-added
 * entry, has a copyright notice, and every licence in the list has a bundled full text. The report
 * comes from Licensee (`licenseeAndroidRelease`, which this test task depends on).
 */
class ThirdPartyTest {
    private val report = File(System.getProperty("glosa.licenseeReport") ?: "build/reports/licensee/androidRelease/artifacts.json")
    private val licences = File(System.getProperty("glosa.licenceAssets") ?: "src/main/assets/licences")

    private val entry = Regex(""""groupId":\s*"([^"]+)",\s*"artifactId":\s*"([^"]+)"""")
    private val licenceId = Regex(""""identifier":\s*"([^"]+)"""")

    @Test
    fun everyLibraryHasACopyrightNotice() {
        val coordinates = entry.findAll(report.readText()).map { it.groupValues[1] to it.groupValues[2] }.toList()
        assertTrue(coordinates.size > 10, "the report lists ${coordinates.size} libraries")
        val missing = coordinates.filter { (g, a) -> ThirdParty.notice(g, a) == null }
        assertTrue(missing.isEmpty(), "no notice for: $missing")
    }

    @Test
    fun everyHandAddedEntryHasACopyrightNotice() {
        assertTrue(ThirdParty.HAND_ADDED.isNotEmpty())
        val missing = ThirdParty.HAND_ADDED.filter { it.notice.isBlank() }.map { it.name }
        assertTrue(missing.isEmpty(), "no notice for: $missing")
    }

    @Test
    fun everyLicenceHasABundledText() {
        val ids = licenceId.findAll(report.readText()).map { it.groupValues[1] }.toSet() + ThirdParty.HAND_ADDED.map { it.licence }
        val missing = ids.filter { !File(licences, "$it.txt").isFile }
        assertTrue(missing.isEmpty(), "no bundled text for: $missing")
    }
}
