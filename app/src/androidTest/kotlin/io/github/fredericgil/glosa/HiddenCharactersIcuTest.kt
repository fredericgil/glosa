// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import android.icu.lang.UCharacter
import android.icu.lang.UProperty
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.fredericgil.glosa.markdown.HiddenCharacters
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** docs/v0.2_spec.md FR-49: the Default_Ignorable_Code_Point list matches the phone's Unicode data. */
@RunWith(AndroidJUnit4::class)
class HiddenCharactersIcuTest {
    @Test
    fun defaultIgnorableListMatchesThePhone() {
        val mismatches = (0..0x10FFFF).filter { cp ->
            UCharacter.hasBinaryProperty(cp, UProperty.DEFAULT_IGNORABLE_CODE_POINT) != HiddenCharacters.isDefaultIgnorable(cp)
        }
        assertTrue(mismatches.isEmpty(), "differ from ICU: " + mismatches.take(20).joinToString { "U+%04X".format(it) })
    }
}
