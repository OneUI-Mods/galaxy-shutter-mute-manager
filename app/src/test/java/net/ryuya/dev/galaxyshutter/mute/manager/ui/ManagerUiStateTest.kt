package net.ryuya.dev.galaxyshutter.mute.manager.ui

import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubAsset
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubRelease
import org.junit.Assert.*
import org.junit.Test

class ManagerUiStateTest {
    private val old = ReleaseRequest("https://example.org/old/releases")
    private val new = ReleaseRequest("https://example.org/new/releases")
    private val release = GitHubRelease("v1", null, GitHubAsset("https://example.org/1.apk", 100))
    private val initial = ManagerUiState().startFetch(old).finishFetch(old, release)

    @Test
    fun changingSourceClearsOldApkAndIgnoresLateSuccessOrFailure() {
        val fetching = initial.startFetch(new)
        assertTrue(fetching.isFetchingRelease)
        assertNull(fetching.latestRelease)
        assertSame(fetching, fetching.finishFetch(old, release))
        assertSame(fetching, fetching.finishFetch(old, null, "late failure"))
        val updated = release.copy(tagName = "v2")
        val result = fetching.finishFetch(new, updated)
        assertEquals(updated, result.latestRelease)
        assertFalse(result.isFetchingRelease)
        assertSame(result, result.finishFetch(old, release))
    }

    @Test
    fun retryingSameUrlInvalidatesPreviousRequestEvenAfterFailure() {
        val retry = ReleaseRequest(old.url)
        val fetching = initial.startFetch(retry)
        assertNull(fetching.latestRelease)
        assertSame(fetching, fetching.finishFetch(old, release))
        val failed = fetching.finishFetch(retry, null, "failed")
        assertFalse(failed.isFetchingRelease)
        assertNull(failed.latestRelease)
        assertEquals("failed", failed.fetchError)
        assertSame(failed, failed.finishFetch(retry, release))
        assertNull(failed.startFetch(new).fetchError)
    }
}
