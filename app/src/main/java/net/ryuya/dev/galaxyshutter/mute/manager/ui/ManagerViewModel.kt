package net.ryuya.dev.galaxyshutter.mute.manager.ui

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.annotation.StringRes
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import net.ryuya.dev.galaxyshutter.mute.manager.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import net.ryuya.dev.galaxyshutter.mute.manager.data.GitHubReleaseRepository
import net.ryuya.dev.galaxyshutter.mute.manager.data.PreferencesRepository
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubRelease
import net.ryuya.dev.galaxyshutter.mute.manager.installer.InstallResult
import net.ryuya.dev.galaxyshutter.mute.manager.installer.ShizukuInstaller
import net.ryuya.dev.galaxyshutter.mute.manager.installer.ShutterMutePackage
import net.ryuya.dev.galaxyshutter.mute.manager.shizuku.ShizukuHelper
import rikka.shizuku.Shizuku

/** Manager アプリのメイン画面 ViewModel インストール・アップデート・設定保存を管理する */
class ManagerViewModel(context: Context) : ViewModel() {

    private val context = context.applicationContext

    private val preferencesRepository = PreferencesRepository(this.context)
    private val releaseRepository = GitHubReleaseRepository(this.context, preferencesRepository)

    /** 画面 UI 状態 */
    private val _uiState = MutableStateFlow(ManagerUiState())
    val uiState = _uiState.asStateFlow()

    /** 設定 URL の Flow（DataStore から） */
    val releasesUrl =
        preferencesRepository.releasesUrl.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            PreferencesRepository.DEFAULT_RELEASES_URL,
        )

    private var releaseFetch: Job? = null
    private val binderReceived = Shizuku.OnBinderReceivedListener { refreshShizuku() }
    private val binderDead = Shizuku.OnBinderDeadListener { refreshShizuku() }

    /** Shizuku 権限結果コールバック */
    private val shizukuPermissionListener =
        Shizuku.OnRequestPermissionResultListener { _, grantResult ->
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                refreshShizuku()
            } else {
                _uiState.update { it.copy(shizukuState = ShizukuState.Denied) }
            }
        }

    init {
        Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)
        checkShizukuAndFetch()
    }

    override fun onCleared() {
        super.onCleared()
        Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
        Shizuku.removeBinderReceivedListener(binderReceived)
        Shizuku.removeBinderDeadListener(binderDead)
    }

    fun checkShizukuAndFetch() {
        refreshShizuku()
        fetchLatestRelease()
    }

    private fun refreshShizuku() {
        val state = runCatching {
            when {
                !ShizukuHelper.isShizukuAvailable() -> ShizukuState.NotRunning
                !ShizukuHelper.hasShizukuPermission() -> ShizukuState.PermissionRequired
                else -> ShizukuState.Ready
            }
        }.getOrDefault(ShizukuState.NotRunning)
        _uiState.update { it.copy(shizukuState = state) }
    }

    fun requestShizukuPermission() {
        runCatching { ShizukuHelper.requestShizukuPermission() }
            .onFailure { refreshShizuku() }
    }

    /** GitHub Releases API から最新リリース情報を取得する */
    fun fetchLatestRelease() {
        releaseFetch?.cancel()
        releaseFetch = viewModelScope.launch {
            _uiState.update { it.copy(isFetchingRelease = true, fetchError = null) }
            try {
                val release = releaseRepository.getLatestRelease()
                val installed = ShutterMutePackage.installed(context.packageManager)
                _uiState.update {
                    it.copy(
                        latestRelease = release,
                        installedVersion = installed?.name,
                        installedUsesLegacyPermission = installed?.needsLegacyPermission == true,
                        isFetchingRelease = false,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isFetchingRelease = false,
                        fetchError =
                            context.getString(
                                net.ryuya.dev.galaxyshutter.mute.manager.R.string
                                    .error_fetch_release,
                                e.localizedMessage,
                            ),
                    )
                }
            }
        }
    }

    fun checkInstalledVersion() {
        val installed = ShutterMutePackage.installed(context.packageManager)
        _uiState.update {
            it.copy(
                installedVersion = installed?.name,
                installedUsesLegacyPermission = installed?.needsLegacyPermission == true,
            )
        }
    }

    fun installOrUpdate() {
        val release = _uiState.value.latestRelease ?: return
        val asset = release.assets.firstOrNull { it.isApk } ?: return
        if (!beginInstall(InstallState.Downloading(0f))) return
        viewModelScope.launch {
            val file = releaseRepository.downloadApk(asset.downloadUrl) { progress ->
                _uiState.update { it.copy(installState = InstallState.Downloading(progress)) }
            }
            if (file == null) {
                failInstall(R.string.error_download_apk)
                return@launch
            }
            try {
                installVerified(file)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                failInstall(R.string.error_processing, error.localizedMessage)
            } finally {
                file.delete()
            }
        }
    }

    fun saveReleasesUrl(url: String) {
        viewModelScope.launch {
            preferencesRepository.saveReleasesUrl(url)
            fetchLatestRelease()
        }
    }

    fun installLocalApk(uri: Uri) {
        if (!beginInstall(InstallState.Installing)) return
        viewModelScope.launch {
            var tempApk: File? = null
            try {
                val file = runInterruptible(Dispatchers.IO) {
                    File.createTempFile("shutter-local-", ".apk", context.cacheDir).also { staged ->
                        tempApk = staged
                        val input = context.contentResolver.openInputStream(uri)
                            ?: throw java.io.IOException(context.getString(R.string.error_open_file))
                        input.use { source -> staged.outputStream().use { source.copyTo(it) } }
                    }
                }
                installVerified(file)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                failInstall(R.string.error_processing, error.localizedMessage)
            } finally {
                tempApk?.delete()
            }
        }
    }

    private suspend fun installVerified(file: File) {
        val archive = withContext(Dispatchers.IO) {
            ShutterMutePackage.archive(context.packageManager, file)
        } ?: run {
            failInstall(R.string.error_untrusted_apk)
            return
        }
        _uiState.update { it.copy(installState = InstallState.Installing) }
        try {
            when (val result = ShizukuInstaller.installApk(file, archive.targetSdk)) {
                is InstallResult.Failure -> failInstall(R.string.error_install_apk, result.message)
                InstallResult.Success -> {
                    val installed = ShutterMutePackage.installed(context.packageManager)
                    if (installed?.code != archive.code || installed.targetSdk != archive.targetSdk) {
                        failInstall(R.string.error_install_verification)
                    } else if (installed.needsLegacyPermission) {
                        grantLegacyPermission()
                    } else {
                        _uiState.update { it.copy(installState = InstallState.Done) }
                    }
                }
            }
        } finally {
            checkInstalledVersion()
        }
    }

    fun grantPermissionOnly() {
        if (ShutterMutePackage.installed(context.packageManager)?.needsLegacyPermission != true ||
            !beginInstall(InstallState.GrantingPermission)
        ) return
        viewModelScope.launch { grantLegacyPermission() }
    }

    private suspend fun grantLegacyPermission() {
        _uiState.update { it.copy(installState = InstallState.GrantingPermission) }
        when (val result = ShizukuInstaller.grantWriteSecureSettings()) {
            InstallResult.Success -> _uiState.update { it.copy(installState = InstallState.Done) }
            is InstallResult.Failure -> failInstall(R.string.error_grant_permission, result.message)
        }
    }

    private fun beginInstall(state: InstallState): Boolean {
        val current = _uiState.value
        if (current.installState != InstallState.Idle && current.installState != InstallState.Done)
            return false
        _uiState.value = current.copy(installState = state, installError = null)
        return true
    }

    private fun failInstall(@StringRes label: Int, vararg args: Any?) {
        val message = context.getString(label, *args)
        _uiState.update { it.copy(installState = InstallState.Idle, installError = message) }
    }

    /** ViewModel ファクトリー */
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ManagerViewModel(context) as T
        }
    }
}

/** Manager 画面の全体 UI 状態 */
data class ManagerUiState(
    val shizukuState: ShizukuState = ShizukuState.Checking,
    val latestRelease: GitHubRelease? = null,
    val installedVersion: String? = null,
    val installedUsesLegacyPermission: Boolean = false,
    val isFetchingRelease: Boolean = false,
    val fetchError: String? = null,
    val installState: InstallState = InstallState.Idle,
    val installError: String? = null,
)

/** Shizuku の準備状態 */
sealed class ShizukuState {
    object Checking : ShizukuState()

    object Ready : ShizukuState()

    object NotRunning : ShizukuState()

    object PermissionRequired : ShizukuState()

    object Denied : ShizukuState()
}

/** インストール処理の進行状態 */
sealed class InstallState {
    object Idle : InstallState()

    data class Downloading(val progress: Float) : InstallState()

    object Installing : InstallState()

    object GrantingPermission : InstallState()

    object Done : InstallState()
}
