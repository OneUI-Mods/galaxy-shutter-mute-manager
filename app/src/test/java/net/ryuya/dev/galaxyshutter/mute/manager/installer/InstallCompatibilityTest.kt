package net.ryuya.dev.galaxyshutter.mute.manager.installer

import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubAssetDto
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubReleaseDto
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.newestInstallableRelease
import org.junit.Assert.*
import org.junit.Test

class InstallCompatibilityTest {
    @Test fun onlyOldTargetsOnAffectedAndroidVersionsUseTheLegacyInstallOption() {
        assertFalse(needsLegacyInstallOption(33, 21))
        assertTrue(needsLegacyInstallOption(34, 21))
        assertFalse(needsLegacyInstallOption(34, 23))
        assertTrue(needsLegacyInstallOption(35, 23))
        assertFalse(needsLegacyInstallOption(35, 24))
        assertFalse(needsLegacyInstallOption(36, 35))
        assertFalse(needsLegacyInstallOption(37, 35))
    }

    @Test fun writePermissionBelongsToTheLegacyBodyOnly() {
        assertTrue(ShutterMutePackage.Version("1.1.3", 5, 21, true).needsLegacyPermission)
        assertFalse(ShutterMutePackage.Version("1.1.3", 5, 21, false).needsLegacyPermission)
        assertFalse(ShutterMutePackage.Version("1.2.1", 7, 35, true).needsLegacyPermission)
        assertFalse(ShutterMutePackage.Version("1.2.1", 7, 35, false).needsLegacyPermission)
    }

    @Test fun newestPublishedApkIncludesPrereleasesAndSkipsDraftsOrSourceOnlyReleases() {
        val apk = GitHubAssetDto("GalaxyShutterMute.apk", "https://example.invalid/body.apk", 100, "uploaded")
        val current = GitHubReleaseDto("v1.2.1", null, "2026-12-01T06:02:58Z", listOf(apk), prerelease = true)
        val stable = current.copy(tagName = "v1.1.2", publishedAt = "2026-11-18T11:23:35Z", prerelease = false)
        val draft = current.copy(tagName = "v2", publishedAt = "2026-12-02T09:00:00Z", draft = true)
        val sourceOnly = draft.copy(draft = false, assets = emptyList())
        assertEquals(current.toRelease(), newestInstallableRelease(listOf(stable, sourceOnly, draft, current)))
        assertNull(newestInstallableRelease(listOf(sourceOnly, draft)))
    }
}
