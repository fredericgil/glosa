// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import kotlin.test.Test
import kotlin.test.assertEquals

/** docs/v0.2_spec.md FR-11 and FR-41: which link targets may be opened, and how D4 shows them. */
class LinksTest {
    private fun open(uri: String, shown: String = uri) = LinkTarget.Open(uri, shown)

    @Test
    fun absoluteWebAddressesOpen() {
        assertEquals(open("https://example.com/a?b=1#c"), Links.classify("https://example.com/a?b=1#c"))
        assertEquals(open("http://example.com"), Links.classify("http://example.com"))
        assertEquals(open("https://example.com:8080/x"), Links.classify("  https://example.com:8080/x  "))
    }

    @Test
    fun schemeAndHostAreNormalisedToLowerCase() {
        assertEquals(open("https://example.com/Path"), Links.classify("HTTPS://Example.COM/Path"))
    }

    @Test
    fun emailKeepsOnlyTheAddress() {
        assertEquals(open("mailto:ana@example.com"), Links.classify("mailto:ana@example.com"))
        assertEquals(
            open("mailto:ana@example.com"),
            Links.classify("mailto:ana@example.com?subject=Hi&body=x&attach=/data/data/app/file&cc=b@example.com"),
        )
    }

    @Test
    fun relativeFragmentsAndOtherSchemesAreRefused() {
        listOf(
            "other.md", "../docs/a.md", "#heading", "/absolute/path", "",
            "file:///sdcard/a.md", "content://x/y", "intent://x#Intent;end", "javascript:alert(1)",
            "data:text/html,hi", "tel:123", "ftp://example.com", "market://details?id=x",
        ).forEach { assertEquals(LinkTarget.Refused, Links.classify(it), it) }
        assertEquals(LinkTarget.Refused, Links.classify(null))
    }

    @Test
    fun malformedAddressesAreRefused() {
        listOf(
            "https:example.com", "https://", "https:///path", "https://exa mple.com", "https://example.com:80a",
            "mailto:", "mailto:?subject=x", "mailto:@example.com", "mailto:ana@", "mailto:a@x.com,b@y.com",
        ).forEach { assertEquals(LinkTarget.Refused, Links.classify(it), it) }
    }

    @Test
    fun nonAsciiHostIsShownAndOpenedInAsciiForm() {
        // Cyrillic "а" in place of the Latin "a": a look-alike of apple.com.
        assertEquals(open("https://xn--pple-43d.com/"), Links.classify("https://аpple.com/"))
        assertEquals(open("mailto:ana@xn--espaa-rta.es"), Links.classify("mailto:ana@españa.es"))
    }

    @Test
    fun invisibleAndDirectionCharactersAreMadeVisible() {
        val target = Links.classify("https://example.com/‮fdp.exe")
        assertEquals(open("https://example.com/‮fdp.exe", "https://example.com/<U+202E>fdp.exe"), target)
        assertEquals("a<U+200B>b", Links.visible("a​b"))
    }

    @Test
    fun aUserPartBeforeTheHostNamesTheRealHost() {
        // FR-51: what comes before the @ is not the site the link goes to.
        val trap = Links.classify("https://google.com@other.example/login") as LinkTarget.Open
        assertEquals("https://google.com@other.example/login", trap.uri)
        assertEquals("other.example", trap.realHost)
        assertEquals("xn--pple-43d.com", (Links.classify("https://me@\u0430pple.com/") as LinkTarget.Open).realHost)
        assertEquals(null, (Links.classify("https://example.com/a@b") as LinkTarget.Open).realHost)
        assertEquals(null, (Links.classify("mailto:someone@example.com") as LinkTarget.Open).realHost)
    }
}
