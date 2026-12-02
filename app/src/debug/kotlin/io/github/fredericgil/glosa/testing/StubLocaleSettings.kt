// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.testing

import android.app.Activity
import android.os.Bundle

/**
 * A test-only screen that answers Android's per-app language request, as another app could
 * (security review of v0.3, finding 6): `LanguageTest` checks that Glosa's Language row never
 * chooses it. Declared in the app's debug manifest, not exported, never in the release build.
 */
class StubLocaleSettings : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        finish()
    }
}
