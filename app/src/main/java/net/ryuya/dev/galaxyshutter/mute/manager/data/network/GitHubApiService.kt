package net.ryuya.dev.galaxyshutter.mute.manager.data.network

import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubRelease
import retrofit2.http.GET
import retrofit2.http.Url

/**
 * GitHub Releases API を呼び出すための Retrofit インターフェース
 */
interface GitHubApiService {

    @GET
    suspend fun getRelease(@Url url: String): GitHubRelease

    @GET
    suspend fun getReleases(@Url url: String): List<GitHubRelease>
}
