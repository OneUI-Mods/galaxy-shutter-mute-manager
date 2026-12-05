package net.ryuya.dev.galaxyshutter.mute.manager.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import net.ryuya.dev.galaxyshutter.mute.manager.R
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubRelease

private val ActionHeight = 56.dp
private val ActionShape = RoundedCornerShape(16.dp)
private val ReleaseNotesHeading = Regex("^#{1,6}\\s+(.+)$")
private val ReleaseNotesBullet = Regex("^(\\s*)[-*] (.+)$")

internal fun releaseNotesForLocale(body: String, language: String): String {
    val sections = Regex("(?m)^##\\s*(日本語|English|変更点|Changes)\\s*$").findAll(body).toList()
    if (sections.isEmpty()) return body.trim()
    val preferred = if (language == "ja") setOf("日本語", "変更点")
        else setOf("English", "Changes")
    val selected = sections.firstOrNull { it.groupValues[1] in preferred } ?: sections.first()
    val end = sections.firstOrNull { it.range.first > selected.range.first }?.range?.first ?: body.length
    return body.substring(selected.range.last + 1, end).trim()
}

/**
 * Manager アプリのメイン画面
 * 最新リリース情報表示・インストール・アップデートボタンを提供する
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    uiState: ManagerUiState,
    onInstall: () -> Unit,
    onInstallLocalApk: (android.net.Uri) -> Unit,
    onGrantPermissionOnly: () -> Unit,
    onRefresh: () -> Unit,
    onRequestShizukuPermission: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_manager),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_refresh))
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.action_settings))
                    }
                }
            )
        }
    ) { innerPadding ->
        val isInstalled = uiState.installedVersion != null
        val latestVersion = uiState.latestRelease?.tagName?.removePrefix("v")
        val isUpToDate = isInstalled && latestVersion != null && run {
            val v1Parts = uiState.installedVersion!!.split(".").map { it.toIntOrNull() ?: 0 }
            val v2Parts = latestVersion.split(".").map { it.toIntOrNull() ?: 0 }
            val maxLen = maxOf(v1Parts.size, v2Parts.size)
            var result = 0
            for (i in 0 until maxLen) {
                val p1 = v1Parts.getOrElse(i) { 0 }
                val p2 = v2Parts.getOrElse(i) { 0 }
                if (p1 != p2) {
                    result = p1.compareTo(p2)
                    break
                }
            }
            result >= 0
        }
        val isActionInProgress = uiState.installState !is InstallState.Idle &&
                uiState.installState !is InstallState.Done
        val isShizukuReady = uiState.shizukuState is ShizukuState.Ready

        Column(
            modifier = Modifier
                .fillMaxSize()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 状態: Shizuku・バージョン・進捗・エラー
            ShizukuStatusBanner(
                shizukuState = uiState.shizukuState,
                onRequestPermission = onRequestShizukuPermission
            )

            InstallStatusCard(
                installedVersion = uiState.installedVersion,
                latestRelease = uiState.latestRelease,
                isFetching = uiState.isFetchingRelease
            )

            if (isActionInProgress) {
                InstallProgressCard(installState = uiState.installState)
            }

            uiState.fetchError?.let { error ->
                ErrorCard(message = error)
            }
            uiState.installError?.let { error ->
                ErrorCard(message = error)
            }

            // 2. 主操作
            Button(
                onClick = onInstall,
                enabled = !isActionInProgress && uiState.latestRelease != null &&
                        !isUpToDate && isShizukuReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = ActionHeight),
                shape = ActionShape
            ) {
                AnimatedContent(targetState = isInstalled, label = "buttonLabel") { installed ->
                    Text(
                        text = when {
                            isActionInProgress -> stringResource(R.string.install_processing)
                            isUpToDate -> stringResource(R.string.install_up_to_date)
                            installed -> stringResource(R.string.install_update)
                            else -> stringResource(R.string.install_app)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (isInstalled) {
                if (uiState.installedUsesLegacyPermission) {
                    SecondaryAction(
                        icon = Icons.Rounded.VpnKey,
                        label = stringResource(R.string.grant_permission_only),
                        enabled = !isActionInProgress && isShizukuReady,
                        onClick = onGrantPermissionOnly
                    )
                } else {
                    Text(
                        text = stringResource(R.string.authorize_in_main_app),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val context = LocalContext.current
                SecondaryAction(
                    icon = Icons.Rounded.OpenInNew,
                    label = stringResource(R.string.open_galaxy_shutter_mute),
                    enabled = true,
                    onClick = {
                        val intent = context.packageManager.getLaunchIntentForPackage("net.ryuya.dev.galaxyshutter.mute")
                        if (intent != null) {
                            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                        } else {
                            android.widget.Toast.makeText(context, R.string.error_open_app, android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }

            val apkPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri != null) {
                    onInstallLocalApk(uri)
                }
            }

            SecondaryAction(
                icon = Icons.Rounded.FolderOpen,
                label = stringResource(R.string.install_from_file),
                enabled = !isActionInProgress && isShizukuReady,
                onClick = { apkPickerLauncher.launch(arrayOf("application/vnd.android.package-archive")) }
            )

            // 3. 参考情報
            uiState.latestRelease?.let { release ->
                val body = release.body
                if (!body.isNullOrEmpty()) {
                    val language = LocalConfiguration.current.locales[0]?.language ?: "en"
                    val localized = remember(body, language) { releaseNotesForLocale(body, language) }
                    ReleaseNotesCard(body = localized, tagName = release.tagName)
                }
            }
        }
    }
}

@Composable
private fun SecondaryAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = ActionHeight),
        shape = ActionShape
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

/** Shizuku 状態バナー Composable */
@Composable
private fun ShizukuStatusBanner(
    shizukuState: ShizukuState,
    onRequestPermission: () -> Unit
) {
    val (icon, label, isOk) = when (shizukuState) {
        is ShizukuState.Ready -> Triple(Icons.Rounded.CheckCircle, stringResource(R.string.shizuku_ready), true)
        is ShizukuState.Checking -> Triple(Icons.Rounded.HourglassEmpty, stringResource(R.string.shizuku_checking), null)
        is ShizukuState.PermissionRequired -> Triple(Icons.Rounded.Warning, stringResource(R.string.shizuku_permission_required), false)
        is ShizukuState.Denied -> Triple(Icons.Rounded.Error, stringResource(R.string.shizuku_denied), false)
        else -> Triple(Icons.Rounded.Warning, stringResource(R.string.shizuku_not_running), false)
    }
    val containerColor = when (isOk) {
        true -> MaterialTheme.colorScheme.primaryContainer
        false -> MaterialTheme.colorScheme.errorContainer
        null -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when (isOk) {
        true -> MaterialTheme.colorScheme.onPrimaryContainer
        false -> MaterialTheme.colorScheme.onErrorContainer
        null -> MaterialTheme.colorScheme.onSurface
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f)
            )
            if (shizukuState is ShizukuState.PermissionRequired || shizukuState is ShizukuState.Denied) {
                FilledTonalButton(
                    onClick = onRequestPermission,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.shizuku_grant_permission))
                }
            }
        }
    }
}

/** インストール現状カード */
@Composable
private fun InstallStatusCard(
    installedVersion: String?,
    latestRelease: GitHubRelease?,
    isFetching: Boolean
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.install_status),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            StatusRow(label = stringResource(R.string.installed_version)) {
                Text(
                    text = installedVersion ?: stringResource(R.string.not_installed),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (installedVersion != null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusRow(label = stringResource(R.string.latest_version)) {
                if (isFetching) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = latestRelease?.tagName ?: stringResource(R.string.fetching),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusRow(label: String, value: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        value()
    }
}

/** インストール進捗カード */
@Composable
private fun InstallProgressCard(installState: InstallState) {
    val progress by animateFloatAsState(
        targetValue = when (installState) {
            is InstallState.Downloading -> installState.progress
            is InstallState.Installing -> 0.8f
            is InstallState.GrantingPermission -> 0.95f
            else -> 1f
        },
        label = "progress"
    )
    val label = when (installState) {
        is InstallState.Downloading -> stringResource(R.string.downloading, (installState.progress * 100).toInt())
        is InstallState.Installing -> stringResource(R.string.installing)
        is InstallState.GrantingPermission -> stringResource(R.string.granting_permission)
        else -> ""
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.titleSmall)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** リリースノートカード */
@Composable
private fun ReleaseNotesCard(body: String, tagName: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.release_notes, tagName),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            val notes = remember(body) {
                buildAnnotatedString {
                    var previousWasHeading = false
                    body.trim().lineSequence().forEach { line ->
                        val heading = ReleaseNotesHeading.matchEntire(line)
                        val bullet = ReleaseNotesBullet.matchEntire(line)
                        if (line.isNotBlank() || !previousWasHeading) {
                            if (length > 0) append('\n')
                            when {
                                heading != null -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                    append(heading.groupValues[1])
                                }
                                bullet != null -> {
                                    append(bullet.groupValues[1])
                                    append("• ")
                                    append(bullet.groupValues[2])
                                }
                                else -> append(line)
                            }
                        }
                        previousWasHeading = heading != null || (previousWasHeading && line.isBlank())
                    }
                }
            }
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** エラーカード */
@Composable
private fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.Error, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
