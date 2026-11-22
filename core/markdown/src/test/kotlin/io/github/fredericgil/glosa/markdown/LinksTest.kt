// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.fredericgil.glosa.markdown

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * docs/v0.2_spec.md FR-11, FR-41, FR-47 to FR-51, FR-64 and the Definitions: which link targets
 * may be opened, and how D4 shows them.
 */
class LinksTest {
    private fun open(uri: String, shown: String = uri, hidden: Boolean = false) = LinkTarget.Open(uri, shown, hidden = hidden)

    private fun refused(vararg targets: String) =
        targets.forEach { assertEquals(LinkTarget.Refused, Links.classify(it), it) }

    private fun opens(target: String, uri: String) = assertEquals(uri, (Links.classify(target) as? LinkTarget.Open)?.uri, target)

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
            Links.classify("mailto:ana@example.com?subject=Hi&body=x&attach=/data/data/app/file&cc=b@example.com&to=c@example.com"),
        )
        opens("mailto:ana@example.com#x", "mailto:ana@example.com")
        opens("MAILTO:Ana@Example.COM", "mailto:Ana@example.com")
    }

    @Test
    fun relativeFragmentsAndOtherSchemesAreRefused() {
        refused(
            "other.md", "../docs/a.md", "#heading", "/absolute/path", "",
            "file:///sdcard/a.md", "content://x/y", "intent://x#Intent;end", "javascript:alert(1)",
            "data:text/html,hi", "tel:123", "ftp://example.com", "market://details?id=x",
        )
        assertEquals(LinkTarget.Refused, Links.classify(null))
    }

    @Test
    fun malformedAddressesAreRefused() {
        refused(
            "https:example.com", "https://", "https:///path", "https://exa mple.com", "https://example.com:80a",
            "https://example.com:", "https://user@/x",
            "mailto:", "mailto:?subject=x", "mailto:@example.com", "mailto:ana@",
        )
    }

    @Test
    fun aBackslashInTheAuthorityIsRefused() {
        // Browsers read `\` as `/`: D4 would show one host and the browser open another.
        refused("https://evil.example\\@good.example/", "https://good.example\\.evil.example/", "https://a\\b.example")
        opens("https://example.com/a\\b", "https://example.com/a\\b")
    }

    @Test
    fun aPercentInTheHostIsRefused() {
        // Browsers decode it, so the host they open would differ from the one D4 shows.
        refused("https://%65xample.com/", "https://example.com%2Fevil.example/", "https://%D0%B0pple.com/")
        opens("https://example.com/a%20b", "https://example.com/a%20b")
    }

    @Test
    fun domainNamesFollowTheLabelRules() {
        opens("https://under_score.example.com/", "https://under_score.example.com/")
        opens("https://localhost/", "https://localhost/")
        opens("https://1.2.3.a/", "https://1.2.3.a/")
        refused("https://example.com./", "https://exa..mple.com/", "https://.example.com/", "https://example.123/", "https://ex!ample.com/")
    }

    @Test
    fun numericHostsMustBeExactIpAddresses() {
        opens("https://127.0.0.1/", "https://127.0.0.1/")
        opens("https://255.255.255.255:8080/", "https://255.255.255.255:8080/")
        refused(
            "https://0x7f.0.0.1/", "https://2130706433/", "https://127.1/", "https://010.0.0.1/",
            "https://256.1.1.1/", "https://1.2.3.4.5/", "https://0177.0.0.1/",
        )
    }

    @Test
    fun ipv6HostsNeedBracketsAndNoZone() {
        opens("https://[::1]/", "https://[::1]/")
        opens("https://[2001:DB8::1]:443/x", "https://[2001:db8::1]:443/x")
        opens("https://[1:2:3:4:5:6:7:8]/", "https://[1:2:3:4:5:6:7:8]/")
        opens("https://[::ffff:192.0.2.1]/", "https://[::ffff:192.0.2.1]/")
        opens("https://[::]/", "https://[::]/")
        refused(
            "https://[fe80::1%25eth0]/", "https://[::1", "https://[1::2::3]/", "https://[12345::]/",
            "https://[1:2:3:4:5:6:7]/", "https://[1:2:3:4:5:6:7:8:9]/", "https://[1:2:3:4:5:6:7::8]/",
            "https://[::ffff:256.0.0.1]/", "https://[:1:2:3:4:5:6:7]/", "https://[::1]x/", "https://::1/",
        )
    }

    @Test
    fun emailAddressesWithASecondRecipientAreRefused() {
        refused(
            "mailto:a@x.com,b@y.com", "mailto:a@x.com;b@y.com", "mailto:a b@x.com", "mailto:a@x.com\nb@y.com",
            "mailto:a@x.com%0Acc:b@y.com", "mailto:a%40x.com@y.com", "mailto:a@x.com\tb", "mailto:a@x.com b",
            "mailto:a@x\\y.com", "mailto:a@x.com/y",
        )
        opens("mailto:ana@[::1]", "mailto:ana@[::1]")
    }

    @Test
    fun theLocalPartUsesOnlyTheAllowedCharacters() {
        // An email app may read a second `@`, `<`, `>` or quotes as another address (Definitions, Email address).
        refused(
            "mailto:a@b@example.com", "mailto:ceo@evil.example@company.example", "mailto:a<b@example.com",
            "mailto:a>b@example.com", "mailto:\"a\"@example.com", "mailto:.a@example.com", "mailto:a.@example.com",
            "mailto:a..b@example.com", "mailto:@example.com", "mailto:añ@example.com", "mailto:a(b)@example.com",
            "mailto:a​na@example.com",
        )
        opens("mailto:a.b+tag@example.com", "mailto:a.b+tag@example.com")
        opens("mailto:o'neil@example.com?subject=x", "mailto:o'neil@example.com")
        // `#` is in the allowed set, but the address already ends at the first `#` (Definitions).
        opens("mailto:!$&'*+-/=^_`{|}~@example.com", "mailto:!$&'*+-/=^_`{|}~@example.com")
    }

    @Test
    fun aTargetLongerThan8192CharactersIsRefused() {
        val start = "https://example.com/"
        val longest = start + "a".repeat(Links.MAX_LENGTH - start.length)
        assertEquals(8_192, longest.length)
        opens(longest, longest)
        opens("  $longest  ", longest)
        refused(longest + "a")
        // Characters, not UTF-16 units: a letter outside the BMP counts once.
        opens(longest.dropLast(2) + "𝐀", longest.dropLast(2) + "𝐀")
    }

    @Test
    fun nonAsciiHostIsShownAndOpenedInAsciiForm() {
        // Cyrillic "а" in place of the Latin "a": a look-alike of apple.com.
        assertEquals(open("https://xn--pple-43d.com/"), Links.classify("https://аpple.com/"))
        assertEquals(open("mailto:ana@xn--espaa-rta.es"), Links.classify("mailto:ana@españa.es"))
        // The conversion maps full-width dots to dots and removes some hidden characters...
        opens("https://example。com/", "https://example.com/")
        assertEquals(open("https://example.com/"), Links.classify("https://exa​mple.com/"))
        // ...and refuses others.
        refused("https://exa‮mple.com/", "https://example.com：80/")
    }

    @Test
    fun hiddenCharactersAreShownAsCodesAndKeptInWhatIsOpened() {
        val cases = mapOf(
            "‮" to "<U+202E>", // right-to-left override (Cf)
            "​" to "<U+200B>", // zero-width space (Cf)
            " " to "<U+00A0>", // no-break space (Zs)
            "ㅤ" to "<U+3164>", // Hangul filler (Lo, default ignorable)
            " " to "<U+2028>", // line separator (Zl)
            " " to "<U+2029>", // paragraph separator (Zp)
            "\t" to "<U+0009>", // tab (Cc)
            "️" to "<U+FE0F>", // variation selector (Mn, default ignorable)
            "󠁁" to "<U+E0041>", // tag letter A (Cf)
        )
        for ((char, code) in cases) {
            val target = Links.classify("https://example.com/a${char}b")
            assertEquals(open("https://example.com/a${char}b", "https://example.com/a${code}b", hidden = true), target, code)
        }
    }

    @Test
    fun anAddressWithoutHiddenCharactersGivesNoWarning() {
        // FR-64: a plain space inside the address is not hidden.
        assertFalse((Links.classify("https://example.com/a b") as LinkTarget.Open).hidden)
        assertFalse((Links.classify("https://example.com/<U+200B>") as LinkTarget.Open).hidden)
        assertTrue((Links.classify("https://example.com/a​b") as LinkTarget.Open).hidden)
    }

    @Test
    fun aUserPartBeforeTheHostNamesTheRealHost() {
        // FR-51: what comes before the @ is not the site the link goes to.
        val trap = Links.classify("https://google.com@other.example/login") as LinkTarget.Open
        assertEquals("https://google.com@other.example/login", trap.uri)
        assertEquals("other.example", trap.realHost)
        assertEquals("xn--pple-43d.com", (Links.classify("https://me@аpple.com/") as LinkTarget.Open).realHost)
        assertEquals("[::1]", (Links.classify("https://me:pw@[::1]:80/") as LinkTarget.Open).realHost)
        assertEquals(null, (Links.classify("https://example.com/a@b") as LinkTarget.Open).realHost)
        assertEquals(null, (Links.classify("mailto:someone@example.com") as LinkTarget.Open).realHost)
    }
}
