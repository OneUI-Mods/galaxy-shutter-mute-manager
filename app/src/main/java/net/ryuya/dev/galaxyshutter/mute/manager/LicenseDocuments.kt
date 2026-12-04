package net.ryuya.dev.galaxyshutter.mute.manager

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
internal fun LicenseDocumentsButton() {
    val context = LocalContext.current
    val entries = listOf(
        stringResource(R.string.license_project_title) to "ui-licenses/project.txt",
        "AndroidX, Compose, Retrofit, OkHttp, Gson, Coil — Apache 2.0" to "ui-licenses/apache.txt",
            "Shizuku API" to "ui-licenses/shizuku.txt",
    )
    var shown by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Pair<String, String>?>(null) }
    TextButton(onClick = { shown = true }) { Text(stringResource(R.string.license_documents_title)) }
    if (!shown) return
    val entry = selected
    AlertDialog(
        onDismissRequest = { if (entry == null) shown = false else selected = null },
        title = { Text(entry?.first ?: stringResource(R.string.license_documents_title)) },
        text = {
            if (entry == null) {
                Column {
                    entries.forEach { component ->
                        TextButton(onClick = { selected = component }, modifier = Modifier.fillMaxWidth()) {
                            Text(component.first)
                        }
                    }
                }
            } else {
                val unavailable = stringResource(R.string.license_cannot_read)
                val text = remember(entry, unavailable) {
                    runCatching { context.assets.open(entry.second).bufferedReader().use { it.readText() } }
                        .getOrElse { unavailable }
                }
                SelectionContainer {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (entry == null) shown = false else selected = null }) {
                Text(stringResource(android.R.string.ok))
            }
        },
    )
}
