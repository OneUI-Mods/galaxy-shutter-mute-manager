package net.ryuya.dev.galaxyshutter.mute.manager.data

import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubReleaseDto
import net.ryuya.dev.galaxyshutter.mute.manager.data.network.GitHubApiService
import okhttp3.Headers.Companion.headersOf
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response

class GitHubReleaseRepositoryTest {
    private val url = "https://example.org/repos/test/app/releases"
    private val gson = Gson()
    private val apk = """{"name":"app.APK","browser_download_url":"https://example.org/app.apk","size":123}"""

    private fun release(fields: String) = gson.fromJson(
        """{"tag_name":"v1","published_at":"2026-12-20T00:00:00Z"$fields}""",
        GitHubReleaseDto::class.java,
    )

    private class FakeApi(
        val individual: GitHubReleaseDto? = null,
        val page: (String) -> Response<List<GitHubReleaseDto>> = { error("Unexpected page") },
    ) : GitHubApiService {
        override suspend fun getRelease(url: String): Response<GitHubReleaseDto> =
            Response.success(individual)
        override suspend fun getReleases(url: String) = page(url)
    }

    @Test
    fun missingNullEmptyAndInvalidAssetsFailValidationOnBothEndpoints() = runBlocking {
        for (fields in listOf("", ""","assets":null""", ""","assets":[]""", ""","assets":[null,{}]""")) {
            val dto = release(fields)
            val repository = GitHubReleaseRepository(FakeApi(dto) { Response.success(listOf(dto)) })
            for (endpoint in listOf(url, "$url/latest")) {
                try {
                    repository.getLatestRelease(endpoint)
                    fail("Expected validation error for $fields")
                } catch (_: NoInstallableReleaseException) {
                    // 検証エラー以外の例外はテストを失敗させる。
                }
            }
        }
    }

    @Test
    fun nullIndividualBodyIsReportedAsAValidationError() {
        assertThrows(NoInstallableReleaseException::class.java) {
            runBlocking { GitHubReleaseRepository(FakeApi()).getLatestRelease("$url/latest") }
        }
    }

    @Test
    fun invalidAssetsAreSkippedBeforeAcceptingAnUploadedHttpsApk() = runBlocking {
        val dto = release(""","assets":[null,{},{"name":"bad.apk"},
            {"name":"plain.apk","browser_download_url":"http://example.org/plain.apk"},
            {"name":"pending.apk","browser_download_url":"https://example.org/bad.apk","state":"starter"},
            {"name":"huge.apk","browser_download_url":"https://example.org/huge.apk","size":536870913},
            {"name":"empty.apk","browser_download_url":"https://example.org/empty.apk","size":0},$apk]""")
        val result = GitHubReleaseRepository(FakeApi(dto)).getLatestRelease("$url/latest")
        assertEquals("v1", result.tagName)
        assertEquals("https://example.org/app.apk", result.apkAsset.downloadUrl)
        assertEquals(123L, result.apkAsset.size)
        assertNull(dto.copy(tagName = null).toRelease())
    }

    @Test
    fun linkParserSelectsNextAcrossHeadersAndRejectsOtherOrigins() {
        val headers = listOf(
            """<$url?page=1>; rel="prev", <$url?page=5>; rel="last"""",
            """<?page=3>; type="application/json"; rel = "next" """,
        )
        assertEquals("$url?page=3", nextPageUrl("$url?page=2", headers))
        assertNull(nextPageUrl(url, headers.take(1)))
        for (target in listOf("http://example.org/", "https://elsewhere.org/", "https://example.org:8443/")) {
            assertNull(nextPageUrl(url, listOf("""<$target>; rel="next"""")))
        }
    }

    @Test
    fun findsApkOnSecondPageAndStopsThere() = runBlocking {
        val requests = mutableListOf<String>()
        val service = FakeApi { page ->
            requests += page
            val first = page == url
            val dto = release(if (first) ""","assets":null""" else ""","assets":[$apk]""")
            val next = if (first) 2 else 3
            Response.success(listOf(dto), headersOf("Link", """<$url?page=$next>; rel="next""""))
        }
        val result = GitHubReleaseRepository(service).getLatestRelease(url)
        assertEquals("https://example.org/app.apk", result.apkAsset.downloadUrl)
        assertEquals(listOf(url, "$url?page=2"), requests)
    }

    @Test
    fun stopsAtRepeatedLinksOrFivePages() = runBlocking {
        for (limit in listOf(1, 5)) {
            var count = 0
            val service = FakeApi {
                count++
                val next = if (limit == 1) url else "$url?page=${count + 1}"
                Response.success(emptyList(), headersOf("Link", """<$next>; rel="next""""))
            }
            try {
                GitHubReleaseRepository(service).getLatestRelease(url)
                fail("Expected no installable APK")
            } catch (_: NoInstallableReleaseException) {
                assertEquals(limit, count)
            }
        }
    }
}
