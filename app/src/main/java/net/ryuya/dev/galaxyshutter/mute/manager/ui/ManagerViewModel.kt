package net.ryuya.dev.galaxyshutter.mute.manager.ui

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.UserManager
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import net.ryuya.dev.galaxyshutter.mute.manager.R
import net.ryuya.dev.galaxyshutter.mute.manager.data.GitHubReleaseRepository
import net.ryuya.dev.galaxyshutter.mute.manager.data.NoInstallableReleaseException
import net.ryuya.dev.galaxyshutter.mute.manager.data.PreferencesRepository
import net.ryuya.dev.galaxyshutter.mute.manager.data.withTemporaryApk
import net.ryuya.dev.galaxyshutter.mute.manager.installer.InstallResult
import net.ryuya.dev.galaxyshutter.mute.manager.installer.ShizukuInstaller
import net.ryuya.dev.galaxyshutter.mute.manager.installer.ShutterMutePackage
import net.ryuya.dev.galaxyshutter.mute.manager.shizuku.ShizukuHelper
import net.ryuya.dev.galaxyshutter.mute.manager.shizuku.ShizukuState
import rikka.shizuku.Shizuku

internal class ManagerViewModel(context: Context) : ViewModel() {
    private val context = context.applicationContext
    private val preferencesRepository by lazy { PreferencesRepository(this.context) }
    private val releaseRepository = GitHubReleaseRepository()
    private val _uiState = MutableStateFlow(ManagerUiState())
    val uiState = _uiState.asStateFlow()

    private var settingsLoad: Job? = null
    private var releaseFetch: Job? = null
    private var versionRefresh: Job? = null
    private val binderReceived = Shizuku.OnBinderReceivedListener { refreshShizuku() }
    private val binderDead = Shizuku.OnBinderDeadListener { refreshShizuku() }
    private val shizukuPermissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == ShizukuHelper.REQUEST_CODE) {
                refreshShizuku(denied = grantResult != PackageManager.PERMISSION_GRANTED)
            }
        }

    init {
        Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        Shizuku.addBinderReceivedListenerSticky(binderReceived)
        Shizuku.addBinderDeadListener(binderDead)
    }

    override fun onCleared() {
        Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
        Shizuku.removeBinderReceivedListener(binderReceived)
        Shizuku.removeBinderDeadListener(binderDead)
        super.onCleared()
    }

    fun refreshDeviceState() {
        refreshShizuku()
        if (uiState.value.isBusy) return
        versionRefresh?.cancel()
        versionRefresh = viewModelScope.launch { refreshInstalledVersion() }
    }

    private fun refreshShizuku(denied: Boolean = false) {
        val state = ShizukuHelper.state(denied)
        _uiState.update { it.copy(shizukuState = state) }
    }

    fun requestShizukuPermission() {
        val state = ShizukuHelper.requestShizukuPermission()
        _uiState.update { it.copy(shizukuState = state) }
    }

    /** 初回ロック解除後に設定を読み、保存済みの配布元が確定するまで通信を開始しない。 */
    fun loadSettings() {
        if (settingsLoad != null) return
        settingsLoad = viewModelScope.launch {
            preferencesRepository.releasesUrl.collect { url ->
                if (url != uiState.value.request?.url) fetchLatestRelease(url)
            }
        }
    }

    fun refresh() {
        refreshDeviceState()
        uiState.value.request?.let { fetchLatestRelease(it.url) }
    }

    private fun fetchLatestRelease(url: String) {
        val request = ReleaseRequest(url)
        _uiState.update { it.startFetch(request) }
        releaseFetch?.cancel()
        releaseFetch = viewModelScope.launch {
            try {
                val release = releaseRepository.getLatestRelease(url)
                _uiState.update { it.finishFetch(request, release) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                val message = if (error is NoInstallableReleaseException) {
                    context.getString(R.string.error_no_apk)
                } else {
                    context.getString(R.string.error_fetch_release, error.localizedMessage.orEmpty())
                }
                _uiState.update { it.finishFetch(request, null, message) }
            }
        }
    }

    fun saveReleasesUrl(url: String) {
        val current = uiState.value
        if (current.isBusy || current.request == null || current.saveState == SaveState.Saving) return
        _uiState.update { it.copy(saveState = SaveState.Saving) }
        viewModelScope.launch {
            val savedUrl = try {
                preferencesRepository.saveReleasesUrl(url)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(saveState = SaveState.Failed) }
                return@launch
            }
            // 読み込み失敗で設定の購読が終了した場合も、確定した URL を即座に反映する。
            if (savedUrl != uiState.value.request?.url) fetchLatestRelease(savedUrl)
            _uiState.update { it.copy(saveState = SaveState.Saved) }
        }
    }

    fun resetSaveState() {
        _uiState.update { it.copy(saveState = SaveState.Idle) }
    }

    private suspend fun refreshInstalledVersion(): ShutterMutePackage.Version? {
        val installed = withContext(Dispatchers.IO) {
            ShutterMutePackage.installed(context.packageManager)
        }
        _uiState.update {
            it.copy(
                installedVersion = installed?.name,
                installedUsesLegacyPermission = installed?.needsLegacyPermission == true,
            )
        }
        return installed
    }

    fun installOrUpdate() {
        val current = uiState.value
        if (current.isFetchingRelease) return
        val asset = current.latestRelease?.apkAsset ?: return
        runInstall(InstallState.Downloading(0f)) {
            withTemporaryApk(context.cacheDir) { file ->
                try {
                    releaseRepository.downloadApk(asset, file) { progress ->
                        _uiState.update { it.copy(installState = InstallState.Downloading(progress)) }
                    }
                } catch (_: IOException) {
                    failInstall(R.string.error_download_apk)
                    return@withTemporaryApk
                }
                installVerified(file)
            }
        }
    }

    fun installLocalApk(uri: Uri) {
        runInstall(InstallState.Installing) {
            val cacheContext = if (context.getSystemService(UserManager::class.java)?.isUserUnlocked == true) {
                context
            } else {
                context.createDeviceProtectedStorageContext()
            }
            withTemporaryApk(cacheContext.cacheDir) { file ->
                runInterruptible {
                    val input = context.contentResolver.openInputStream(uri)
                        ?: throw IOException(context.getString(R.string.error_open_file))
                    input.use { source -> file.outputStream().use { source.copyTo(it) } }
                }
                installVerified(file)
            }
        }
    }

    private fun runInstall(initial: InstallState, action: suspend () -> Unit) {
        val current = uiState.value
        if (current.isBusy || current.saveState == SaveState.Saving) return
        if (current.shizukuState != ShizukuState.Ready) return
        versionRefresh?.cancel()
        _uiState.update { it.copy(installState = initial, installError = null) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                failInstall(R.string.error_processing, error.localizedMessage.orEmpty())
            }
        }
    }

    /** 呼び出し元の入出力用コルーチンで署名を検証し、導入後の照会結果を画面表示にも使う。 */
    private suspend fun installVerified(file: File) {
        val archive = ShutterMutePackage.archive(context.packageManager, file)
        if (archive == null) {
            failInstall(R.string.error_untrusted_apk)
            return
        }
        _uiState.update { it.copy(installState = InstallState.Installing) }
        val result = ShizukuInstaller.installApk(file, archive.targetSdk)
        val installed = refreshInstalledVersion()
        when {
            result == InstallResult.TestOnlyApk ->
                failInstall(R.string.error_install_apk, context.getString(R.string.error_test_only_apk))
            result is InstallResult.Failure -> failInstall(R.string.error_install_apk, result.message)
            installed?.code != archive.code || installed.targetSdk != archive.targetSdk ->
                failInstall(R.string.error_install_verification)
            installed.needsLegacyPermission -> grantLegacyPermission(installed)
            else -> _uiState.update { it.copy(installState = InstallState.Done) }
        }
    }

    fun grantPermissionOnly() {
        runInstall(InstallState.GrantingPermission) {
            val installed = refreshInstalledVersion()
            if (installed?.needsLegacyPermission == true) {
                grantLegacyPermission(installed)
            } else {
                _uiState.update { it.copy(installState = InstallState.Idle) }
            }
        }
    }

    private suspend fun grantLegacyPermission(installed: ShutterMutePackage.Version) {
        _uiState.update { it.copy(installState = InstallState.GrantingPermission) }
        when (val result = ShizukuInstaller.grantWriteSecureSettings(installed)) {
            InstallResult.Success -> _uiState.update { it.copy(installState = InstallState.Done) }
            InstallResult.TestOnlyApk ->
                failInstall(R.string.error_grant_permission, context.getString(R.string.error_test_only_apk))
            is InstallResult.Failure -> failInstall(R.string.error_grant_permission, result.message)
        }
    }

    private fun failInstall(@StringRes label: Int, vararg args: Any?) {
        val message = context.getString(label, *args)
        _uiState.update { it.copy(installState = InstallState.Idle, installError = message) }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ManagerViewModel(context) as T
    }
}
