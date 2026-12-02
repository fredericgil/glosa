// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.Test

/** docs/spec.md FR-98: the Language row shows the language's own name, or System default when none is chosen. */
class LanguageNameTest {
    @Test
    fun noLanguageChosenIsSystemDefault() {
        assertNull(languageName(emptyList()))
        assertNull(languageName(listOf("")))
    }

    @Test
    fun eachLanguageInItsOwnName() {
        assertEquals("English", languageName(listOf("en")))
        assertEquals("Español", languageName(listOf("es")))
    }

    @Test
    fun theRegionDoesNotChangeTheName() {
        assertEquals("English", languageName(listOf("en-GB")))
        assertEquals("Español", languageName(listOf("es-ES")))
        assertEquals("Español", languageName(listOf("es-419")))
    }

    @Test
    fun theFirstChosenLanguageCounts() {
        assertEquals("Español", languageName(listOf("es", "en")))
    }

    @Test
    fun aLanguageGlosaDoesNotListStillGetsItsOwnName() {
        assertEquals("Français", languageName(listOf("fr")))
    }
}
