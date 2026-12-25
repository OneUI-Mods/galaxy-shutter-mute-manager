package net.ryuya.dev.galaxyshutter.mute.manager.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.ryuya.dev.galaxyshutter.mute.manager.LicenseDocumentsButton
import net.ryuya.dev.galaxyshutter.mute.manager.R
import net.ryuya.dev.galaxyshutter.mute.manager.ui.theme.MaterialYouCard
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * GitHub Releases URL を設定する画面
 * ユーザーが独自のフォークリポジトリ URL などに変更できる
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    currentUrl: String?,
    saveState: SaveState,
    dynamicColor: Boolean,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    // 復元された入力を、後から届く保存済みの URL で上書きしない。
    var editedUrl by rememberSaveable { mutableStateOf<String?>(null) }
    val urlInput = editedUrl ?: currentUrl.orEmpty()
    val saving = saveState == SaveState.Saving
    val isInvalid = remember(urlInput) {
        !urlInput.trim().startsWith("https://", ignoreCase = true) || urlInput.toHttpUrlOrNull()?.isHttps != true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !saving) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            )
        }
    ) { innerPadding ->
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
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { editedUrl = it },
                        enabled = !saving && currentUrl != null,
                        label = { Text(stringResource(R.string.github_releases_url)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        isError = currentUrl != null && isInvalid,
                        supportingText = {
                            val hint = if (currentUrl != null && isInvalid) R.string.invalid_url
                            else R.string.github_releases_url_desc
                            Text(stringResource(hint))
                        }
                    )
                }
            }

            if (saveState == SaveState.Failed) {
                Text(stringResource(R.string.error_save_url), color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = { onSave(urlInput.trim()) },
                enabled = !saving && currentUrl != null && urlInput.trim() != currentUrl && !isInvalid,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(painterResource(R.drawable.ic_save), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge)
            }
            MaterialYouCard(checked = dynamicColor)
            LicenseDocumentsButton(dynamicColor)
        }
    }
}
