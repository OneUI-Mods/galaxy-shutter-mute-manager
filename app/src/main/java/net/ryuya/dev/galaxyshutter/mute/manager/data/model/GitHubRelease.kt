package net.ryuya.dev.galaxyshutter.mute.manager.data.model

import com.google.gson.annotations.SerializedName
import net.ryuya.dev.galaxyshutter.mute.manager.data.DownloadTransfer
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/** Gson が欠損値や明示的な null を読み込む境界。配列の要素も検証する。 */
internal data class GitHubReleaseDto(
    @SerializedName("tag_name") val tagName: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("published_at") val publishedAt: String? = null,
    @SerializedName("assets") val assets: List<GitHubAssetDto?>? = null,
    @SerializedName("draft") val draft: Boolean? = null,
    @SerializedName("prerelease") val prerelease: Boolean? = null,
) {
    fun toRelease(): GitHubRelease? {
        if (draft == true) return null
        val tag = tagName?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val apk = assets?.firstNotNullOfOrNull { it?.toApk() } ?: return null
        return GitHubRelease(tag, body, apk)
    }
}

internal data class GitHubAssetDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("browser_download_url") val downloadUrl: String? = null,
    @SerializedName("size") val size: Long? = null,
    @SerializedName("state") val state: String? = null,
) {
    fun toApk(): GitHubAsset? {
        if (state != null && state != "uploaded") return null
        if (name?.endsWith(".apk", ignoreCase = true) != true) return null
        if (size != null && size !in 1..DownloadTransfer.MAX_BYTES) return null
        val url = downloadUrl?.toHttpUrlOrNull()?.takeIf { it.isHttps } ?: return null
        return GitHubAsset(url.toString(), size)
    }
}

/** 画面とインストーラにはダウンロード可能な APK があるリリースだけを渡す。 */
data class GitHubRelease(val tagName: String, val body: String?, val apkAsset: GitHubAsset)

data class GitHubAsset(val downloadUrl: String, val size: Long?)

/** プレリリースを含め、公開日時の新しい順に有効な APK を探す。 */
internal fun newestInstallableRelease(releases: List<GitHubReleaseDto?>): GitHubRelease? =
    releases.filterNotNull()
        .filter { !it.publishedAt.isNullOrBlank() }
        .sortedByDescending { it.publishedAt }
        .firstNotNullOfOrNull { it.toRelease() }
