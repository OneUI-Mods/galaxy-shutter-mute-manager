package net.ryuya.dev.galaxyshutter.mute.manager.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.ryuya.dev.galaxyshutter.mute.manager.R
import net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHubRelease
import net.ryuya.dev.galaxyshutter.mute.manager.installer.ShutterMutePackage
import net.ryuya.dev.galaxyshutter.mute.manager.shizuku.ShizukuHelper
import net.ryuya.dev.galaxyshutter.mute.manager.shizuku.ShizukuState

private val ActionHeight = 56.dp
private val ActionShape = RoundedCornerShape(16.dp)
private val ReleaseNotesHeading = Regex("^#{1,6}\\s+(.+)$")
private val ReleaseNotesBullet = Regex("^(\\s*)[-*] (.+)$")
private val ReleaseNotesHeadings = mapOf(
    "ja" to listOf("日本語", "変更点"),
    "en" to listOf("English", "Changes"),
    "zh" to listOf("简体中文", "中文", "更新内容", "更新日志"),
    "zh-TW" to listOf("繁體中文", "正體中文", "更新內容", "更新日誌"),
    "ko" to listOf("한국어", "변경 사항", "변경사항"),
    "ru" to listOf("Русский", "Изменения"),
    "pt" to listOf("Português (Brasil)", "Português", "Alterações"),
    "id" to listOf("Bahasa Indonesia", "Indonesia", "Perubahan"),
    "in" to listOf("Bahasa Indonesia", "Indonesia", "Perubahan"),
    "tr" to listOf("Türkçe", "Değişiklikler"),
    "es" to listOf("Español", "Cambios"),
)
private val ReleaseNotesSection = Regex(
    """(?m)^##\s*(${ReleaseNotesHeadings.values.flatten().distinct().joinToString("|") { Regex.escape(it) }})\s*$"""
)

internal fun releaseNotesForLocale(body: String, language: String): String {
    val sections = ReleaseNotesSection.findAll(body).toList()
    if (sections.isEmpty()) return body.trim()

    fun sectionFor(code: String): MatchResult? {
        val headings = ReleaseNotesHeadings[code] ?: return null
        return sections.firstOrNull { it.groupValues[1] in headings }
    }

    // 地域付きタグ（zh-TW 等）で一致しない場合は基本言語コード、さらに英語へフォールバックする
    val baseLanguage = language.substringBefore('-').substringBefore('_')
    val selected = sectionFor(language)
        ?: sectionFor(baseLanguage)
        ?: sectionFor("en")
        ?: sections.first()
    val end = sections.firstOrNull { it.range.first > selected.range.first }?.range?.first ?: body.length
    return body.substring(selected.range.last + 1, end).trim()
}

/**
 * Manager アプリのメイン画面
 * 最新リリース情報表示・インストール・アップデートボタンを提供する
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen(
    uiState: ManagerUiState,
    unlocked: Boolean,
    onInstall: () -> Unit,
    onInstallLocalApk: (android.net.Uri) -> Unit,
    onGrantPermissionOnly: () -> Unit,
    onRefresh: () -> Unit,
    onRequestShizukuPermission: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    fun openApp(packageName: String, @StringRes error: Int) {
        scope.launch {
            context.launchExternal(error) {
                val intent = withContext(Dispatchers.IO) {
                    context.packageManager.getLaunchIntentForPackage(packageName)
                } ?: throw ActivityNotFoundException()
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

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
                    IconButton(onClick = onNavigateToSettings, enabled = unlocked && !uiState.isBusy) {
                        Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.action_settings))
                    }
                }
            )
        }
    ) { innerPadding ->
        val isInstalled = uiState.installedVersion != null
        val latestTag = uiState.latestRelease?.tagName
        val isUpToDate = remember(uiState.installedVersion, latestTag) {
            isVersionUpToDate(uiState.installedVersion, latestTag)
        }
        val isActionInProgress = uiState.isBusy
        val isShizukuReady = uiState.shizukuState == ShizukuState.Ready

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
                onRequestPermission = onRequestShizukuPermission,
                onOpenShizuku = { openApp(ShizukuHelper.PACKAGE_NAME, R.string.error_open_shizuku) },
            )

            if (!unlocked) Text(stringResource(R.string.unlock_for_releases))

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
                enabled = !isActionInProgress && !uiState.isFetchingRelease && uiState.latestRelease != null &&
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
                        icon = painterResource(R.drawable.ic_vpn_key),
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

                SecondaryAction(
                    icon = painterResource(R.drawable.ic_open_in_new),
                    label = stringResource(R.string.open_galaxy_shutter_mute),
                    enabled = true,
                    onClick = { openApp(ShutterMutePackage.NAME, R.string.error_open_app) },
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
                icon = painterResource(R.drawable.ic_folder_open),
                label = stringResource(R.string.install_from_file),
                enabled = !isActionInProgress && isShizukuReady,
                onClick = {
                    context.launchExternal(R.string.error_open_picker) {
                        apkPickerLauncher.launch(arrayOf("application/vnd.android.package-archive"))
                    }
                }
            )

            // 3. 参考情報
            uiState.latestRelease?.let { release ->
                val body = release.body
                if (!body.isNullOrEmpty()) {
                    val locale = LocalConfiguration.current.locales[0]
                    val language = when {
                        locale == null -> "en"
                        locale.language == "zh" &&
                            (locale.country.equals("TW", ignoreCase = true) ||
                                locale.script.equals("Hant", ignoreCase = true)) -> "zh-TW"
                        else -> locale.language
                    }
                    val localized = remember(body, language) { releaseNotesForLocale(body, language) }
                    ReleaseNotesCard(body = localized, tagName = release.tagName)
                }
            }
        }
    }
}

private inline fun Context.launchExternal(@StringRes error: Int, launch: () -> Unit) {
    try {
        launch()
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun SecondaryAction(
    icon: Painter,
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
    onRequestPermission: () -> Unit,
    onOpenShizuku: () -> Unit,
) {
    val label = when (shizukuState) {
        ShizukuState.Ready -> R.string.shizuku_ready
        ShizukuState.Checking -> R.string.shizuku_checking
        ShizukuState.PermissionRequired -> R.string.shizuku_permission_required
        ShizukuState.Denied -> R.string.shizuku_denied
        ShizukuState.PermanentlyDenied -> R.string.shizuku_permanently_denied
        ShizukuState.UnsupportedVersion -> R.string.shizuku_unsupported_version
        ShizukuState.NotRunning -> R.string.shizuku_not_running
    }
    val icon = when (shizukuState) {
        ShizukuState.Ready -> rememberVectorPainter(Icons.Rounded.CheckCircle)
        ShizukuState.Checking -> painterResource(R.drawable.ic_hourglass_empty)
        ShizukuState.Denied, ShizukuState.PermanentlyDenied -> painterResource(R.drawable.ic_error)
        else -> rememberVectorPainter(Icons.Rounded.Warning)
    }
    val isOk = when (shizukuState) {
        ShizukuState.Checking -> null
        ShizukuState.Ready -> true
        else -> false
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
                text = stringResource(label),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f)
            )
            when (shizukuState) {
                ShizukuState.PermissionRequired, ShizukuState.Denied ->
                    FilledTonalButton(onClick = onRequestPermission, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.shizuku_grant_permission))
                    }
                ShizukuState.UnsupportedVersion, ShizukuState.PermanentlyDenied, ShizukuState.NotRunning ->
                    FilledTonalButton(onClick = onOpenShizuku, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.open_shizuku))
                    }
                ShizukuState.Checking, ShizukuState.Ready -> Unit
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
                        text = latestRelease?.tagName ?: "—",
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
        is InstallState.Downloading -> stringResource(R.string.downloading, (installState.progress * 100).roundToInt())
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
            Icon(painterResource(R.drawable.ic_error), contentDescription = null, modifier = Modifier.size(20.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
