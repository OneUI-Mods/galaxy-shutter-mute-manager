package net.ryuya.dev.galaxyshutter.mute.manager.ui

import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubRelease
import net.ryuya.dev.galaxyshutter.mute.manager.shizuku.ShizukuState

/** 同じ URL の再取得も別のリクエストとして識別する。 */
internal class ReleaseRequest(val url: String)

internal data class ManagerUiState(
    val shizukuState: ShizukuState = ShizukuState.Checking,
    val request: ReleaseRequest? = null,
    val latestRelease: GitHubRelease? = null,
    val installedVersion: String? = null,
    val installedUsesLegacyPermission: Boolean = false,
    val isFetchingRelease: Boolean = false,
    val fetchError: String? = null,
    val installState: InstallState = InstallState.Idle,
    val installError: String? = null,
    val saveState: SaveState = SaveState.Idle,
) {
    val isBusy get() = installState != InstallState.Idle && installState != InstallState.Done

    fun startFetch(request: ReleaseRequest) =
        copy(request = request, latestRelease = null, isFetchingRelease = true, fetchError = null)

    fun finishFetch(request: ReleaseRequest, release: GitHubRelease?, error: String? = null): ManagerUiState {
        if (this.request !== request || !isFetchingRelease) return this
        return copy(isFetchingRelease = false, latestRelease = release, fetchError = error)
    }
}

internal enum class SaveState { Idle, Saving, Saved, Failed }

internal sealed class InstallState {
    object Idle : InstallState()
    data class Downloading(val progress: Float) : InstallState()
    object Installing : InstallState()
    object GrantingPermission : InstallState()
    object Done : InstallState()
}
