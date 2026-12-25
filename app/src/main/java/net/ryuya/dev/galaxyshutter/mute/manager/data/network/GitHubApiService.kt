package net.ryuya.dev.galaxyshutter.mute.manager.data.network

import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubReleaseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url

internal interface GitHubApiService {
    @GET
    suspend fun getRelease(@Url url: String): Response<GitHubReleaseDto>

    @GET
    suspend fun getReleases(@Url url: String): Response<List<GitHubReleaseDto>>
}
