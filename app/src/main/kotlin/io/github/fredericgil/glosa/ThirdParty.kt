// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa

import org.json.JSONArray

/** One entry of the third-party list (docs/v0.2_spec.md FR-37, FR-54). */
data class Library(val name: String, val version: String, val licence: String, val notice: String)

/**
 * FR-37: the libraries in the release APK come from the build's dependency report (Licensee's
 * `artifacts.json` asset); material that is not a Maven dependency is added here by hand.
 * The copyright notices are kept here because the report has none (BSD-2-Clause and MIT require
 * them in binary distributions).
 */
object ThirdParty {
    const val REPORT_ASSET = "app/cash/licensee/artifacts.json"

    /** Not a Maven dependency: the icons in res/drawable. */
    val HAND_ADDED = listOf(
        Library("Material Symbols (icons)", "2026-11-19", "Apache-2.0", "Copyright Google LLC"),
    )

    /** Copyright notice per group, most specific first. */
    private val NOTICES = listOf(
        "org.commonmark:" to "Copyright (c) 2015, Atlassian Pty Ltd",
        "org.nibor.autolink:" to "Copyright (c) 2015 Robin Stocker",
        "androidx." to "Copyright The Android Open Source Project",
        "com.google.guava:" to "Copyright The Guava Authors",
        "org.jetbrains.kotlin:" to "Copyright JetBrains s.r.o. and Kotlin Programming Language contributors",
        "org.jetbrains.kotlinx:" to "Copyright JetBrains s.r.o. and contributors",
        "org.jetbrains:annotations" to "Copyright JetBrains s.r.o.",
        "org.jspecify:" to "Copyright The JSpecify Authors",
    )

    /** The notice for a Maven coordinate, or null if none is known (ThirdPartyTest fails then). */
    fun notice(groupId: String, artifactId: String): String? {
        val coordinate = "$groupId:$artifactId"
        return NOTICES.firstOrNull { (prefix, _) -> coordinate.startsWith(prefix) }?.second
    }

    /** Parses the report into the list shown in the app, sorted by name, with the hand-added entries. */
    fun parse(json: String): List<Library> {
        val array = JSONArray(json)
        val fromReport = (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val group = o.getString("groupId")
            val artifact = o.getString("artifactId")
            val licences = o.optJSONArray("spdxLicenses")
            val licence = if (licences != null && licences.length() > 0) licences.getJSONObject(0).getString("identifier") else "?"
            Library(
                name = o.optString("name").ifBlank { artifact },
                version = o.getString("version"),
                licence = licence,
                notice = notice(group, artifact) ?: "",
            )
        }
        return (fromReport + HAND_ADDED).sortedBy { it.name.lowercase() }
    }
}
