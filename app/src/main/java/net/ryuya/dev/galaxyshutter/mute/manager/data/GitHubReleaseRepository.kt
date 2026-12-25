package net.ryuya.dev.galaxyshutter.mute.manager.data

import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubAsset
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubRelease
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.newestInstallableRelease
import net.ryuya.dev.galaxyshutter.mute.manager.data.network.GitHubApiService
import net.ryuya.dev.galaxyshutter.mute.manager.data.network.RetrofitClient
import okhttp3.HttpUrl.Companion.toHttpUrl
import retrofit2.HttpException
import retrofit2.Response

internal class NoInstallableReleaseException : IOException("No release with a valid APK")

private const val MAX_PAGES = 5
private val linkEntry = Regex("""<([^>]+)>([^,<]*)""")
private val nextRelation = Regex(""";\s*rel\s*=\s*(?:"next"|next)\s*(?:;|$)""", RegexOption.IGNORE_CASE)

/** 配布元と同じ HTTPS オリジンの次ページだけを辿る。 */
internal fun nextPageUrl(currentUrl: String, headers: List<String>): String? {
    val current = currentUrl.toHttpUrl()
    for (header in headers) {
        for (entry in linkEntry.findAll(header)) {
            if (!nextRelation.containsMatchIn(entry.groupValues[2])) continue
            val next = current.resolve(entry.groupValues[1]) ?: continue
            if (next.isHttps && next.host == current.host && next.port == current.port) {
                return next.toString()
            }
        }
    }
    return null
}

private fun <T> Response<T>.checkedBody(): T? {
    if (!isSuccessful) {
        errorBody()?.close()
        throw HttpException(this)
    }
    return body()
}

internal class GitHubReleaseRepository(api: GitHubApiService? = null) {
    private val service by lazy { api ?: RetrofitClient.apiService }

    suspend fun getLatestRelease(url: String): GitHubRelease = withContext(Dispatchers.IO) {
        val source = url.toHttpUrl()
        require(source.isHttps)
        if (!source.encodedPath.trimEnd('/').endsWith("/releases")) {
            return@withContext service.getRelease(url).checkedBody()?.toRelease()
                ?: throw NoInstallableReleaseException()
        }

        val visited = mutableSetOf<String>()
        var page = url
        while (visited.size < MAX_PAGES && visited.add(page)) {
            val response = service.getReleases(page)
            newestInstallableRelease(response.checkedBody().orEmpty())?.let { return@withContext it }
            page = nextPageUrl(page, response.headers().values("Link")) ?: break
        }
        throw NoInstallableReleaseException()
    }

    /** 呼び出し側が所有する一時ファイルへ書き込み、検証前の APK を共有しない。 */
    suspend fun downloadApk(asset: GitHubAsset, file: File, onProgress: (Float) -> Unit) =
        withContext(Dispatchers.IO) {
            val active = currentCoroutineContext()
            val request = URL(asset.downloadUrl).openConnection() as HttpURLConnection
            try {
                request.connectTimeout = 15_000
                request.readTimeout = 20_000
                if (request.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IOException("Download HTTP ${request.responseCode}")
                }
                request.inputStream.use { input ->
                    DownloadTransfer.write(
                        input, file, asset.size ?: request.contentLengthLong, onProgress,
                        checkActive = { active.ensureActive() },
                    )
                }
            } finally {
                request.disconnect()
            }
        }
}

/** 生成からインストール終了まで所有権を移さず、呼び出し元への復帰時にキャンセルされても削除する。 */
internal suspend fun withTemporaryApk(directory: File, useApk: suspend (File) -> Unit) =
    withContext(Dispatchers.IO) {
        val file = File.createTempFile("shutter-", ".apk", directory)
        try {
            useApk(file)
        } finally {
            withContext(NonCancellable) { Files.deleteIfExists(file.toPath()) }
        }
    }
