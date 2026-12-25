package net.ryuya.dev.galaxyshutter.mute.manager.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.ryuya.dev.galaxyshutter.mute.manager.ui.theme.ManagerTheme
import net.ryuya.dev.galaxyshutter.mute.manager.ui.theme.rememberMaterialYouEnabled
import net.ryuya.dev.galaxyshutter.mute.manager.ui.theme.rememberUserUnlocked

@Composable
fun ManagerApp() {
    val context = LocalContext.current
    val viewModel: ManagerViewModel = viewModel(factory = ManagerViewModel.Factory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentScreen by rememberSaveable { mutableStateOf(Screen.Main) }
    val unlocked = rememberUserUnlocked()
    val dynamicColor = rememberMaterialYouEnabled(unlocked)

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshDeviceState() }
    LaunchedEffect(unlocked) {
        if (unlocked) viewModel.loadSettings()
    }

    // 保存中に画面が再生成されても、新しい画面で成功を確認してから戻る。
    LaunchedEffect(uiState.saveState) {
        if (uiState.saveState == SaveState.Saved) {
            currentScreen = Screen.Main
            viewModel.resetSaveState()
        }
    }

    ManagerTheme(dynamicColor = dynamicColor) {
        Surface(color = MaterialTheme.colorScheme.background) {
            if (currentScreen == Screen.Main || !unlocked) {
                MainScreen(
                    uiState = uiState,
                    unlocked = unlocked,
                    onInstall = viewModel::installOrUpdate,
                    onInstallLocalApk = viewModel::installLocalApk,
                    onGrantPermissionOnly = viewModel::grantPermissionOnly,
                    onRefresh = viewModel::refresh,
                    onRequestShizukuPermission = viewModel::requestShizukuPermission,
                    onNavigateToSettings = { currentScreen = Screen.Settings },
                )
            } else {
                val goBack = {
                    if (uiState.saveState != SaveState.Saving) {
                        viewModel.resetSaveState()
                        currentScreen = Screen.Main
                    }
                }
                BackHandler(onBack = goBack)
                SettingsScreen(
                    currentUrl = uiState.request?.url,
                    saveState = uiState.saveState,
                    dynamicColor = dynamicColor,
                    onSave = viewModel::saveReleasesUrl,
                    onBack = goBack,
                )
            }
        }
    }
}

private enum class Screen { Main, Settings }
