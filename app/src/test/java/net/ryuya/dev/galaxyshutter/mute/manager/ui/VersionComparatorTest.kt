package net.ryuya.dev.galaxyshutter.mute.manager.ui

import org.junit.Assert.*
import org.junit.Test

class VersionComparatorTest {
    @Test fun acceptsUppercaseAndLowercasePrefixesAndSurroundingWhitespace() {
        assertOlder("1.1.0", "V1.2.0")
        assertEquivalent("V1.2.0", "1.2.0")
        assertEquivalent("v1.2.0", "V1.2.0")
        assertEquivalent("  V1.2.0\n", "\tv1.2.0 ")
    }

    @Test fun treatsMissingCorePartsAsZero() {
        assertEquivalent("1.2", "v1.2.0")
        assertOlder("1.2.0", "v2")
        assertOlder("v1.2.3", "1.2.3.1")
    }

    @Test fun comparesCoreBeforeStableAndPreReleaseStatus() {
        assertOlder("1.2.3-rc1", "v1.2.3")
        assertTrue(isVersionUpToDate("1.2.3", "v1.2.3-rc1"))
        assertOlder("1.2.0", "v1.2.1-beta1")
    }

    @Test fun comparesPreReleaseIdentifiersByTypeValueAndCount() {
        assertOlder("1.2.3-beta.2", "v1.2.3-beta.10")
        assertOlder("1.2.3-1", "v1.2.3-alpha")
        assertOlder("1.2.3-alpha", "v1.2.3-alpha.1")
        assertOlder("1.2.3-beta-1", "v1.2.3-beta-2")
        assertOlder("1.2.3-Beta", "v1.2.3-alpha")
    }

    @Test fun followsSemVerPrecedenceOrder() {
        val versions = listOf(
            "1.0.0-alpha",
            "1.0.0-alpha.1",
            "1.0.0-alpha.beta",
            "1.0.0-beta",
            "1.0.0-beta.2",
            "1.0.0-beta.11",
            "1.0.0-rc.1",
            "1.0.0"
        )
        for ((older, newer) in versions.zipWithNext()) {
            assertOlder(older, newer)
        }
    }

    @Test fun comparesNumbersBeyondLongRangeWithoutOverflow() {
        assertOlder("1.2.9999999999999999999", "1.2.10000000000000000000")
        assertOlder("1.2.3-beta.9999999999999999999", "1.2.3-beta.10000000000000000000")
    }

    @Test fun ignoresBuildMetadataIncludingHyphens() {
        assertEquivalent("1.2.3+build.1", "v1.2.3+build.2")
        assertEquivalent("1.2.3+build-1", "v1.2.3")
        assertEquivalent("1.2.3-rc.1+sha-abc", "V1.2.3-rc.1+sha-def")
        assertEquals(listOf("beta-1", "2"), parseSemVer("1.2.3-beta-1.2+build-1")?.preRelease)
    }

    @Test fun missingVersionsAreNeverUpToDate() {
        assertFalse(isVersionUpToDate(null, "v1.2.3"))
        assertFalse(isVersionUpToDate("1.2.3", null))
        assertFalse(isVersionUpToDate(null, null))
    }

    @Test fun rejectsMalformedVersionsOnEitherSide() {
        val invalidVersions = listOf(
            "", "  ", "v", "V", "nightly", "vV1.2.3", "+1.2.3",
            ".1", "1..2", "1.2.", "1.2.x", "1.２.3", "-alpha",
            "1.2.3-", "1.2.3-alpha..1", "1.2.3-alpha.", "1.2.3-rc_1", "1.2.3-α"
        )
        for (raw in invalidVersions) {
            assertNull(raw, parseSemVer(raw))
            assertFalse(raw, isVersionUpToDate(raw, "0"))
            assertFalse(raw, isVersionUpToDate("1.2.3", raw))
        }
    }

    private fun assertOlder(older: String, newer: String) {
        assertFalse("$older < $newer", isVersionUpToDate(older, newer))
        assertTrue("$newer > $older", isVersionUpToDate(newer, older))
    }

    private fun assertEquivalent(left: String, right: String) {
        assertTrue("$left >= $right", isVersionUpToDate(left, right))
        assertTrue("$right >= $left", isVersionUpToDate(right, left))
    }
}
