package net.ryuya.dev.galaxyshutter.mute.manager

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.io.IOException
import net.ryuya.dev.galaxyshutter.mute.manager.ui.theme.ManagerTheme

@Composable
internal fun LicenseDocumentsButton() {
    val context = LocalContext.current
    TextButton(onClick = { context.startActivity(Intent(context, LicenseDocumentsActivity::class.java)) }) {
        Text(stringResource(R.string.license_documents_title))
    }
}

class LicenseDocumentsActivity : ComponentActivity() {
    private data class Document(val title: String, val identifier: String?, val asset: String, val project: Boolean = false)

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        enableEdgeToEdge()
        setContent { ManagerTheme { Reader() } }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun Reader() {
        val documents = listOf(
            Document(getString(R.string.license_project_title), "MIT", "ui-licenses/project.txt", project = true),
            Document("Shizuku API", "MIT", "ui-licenses/shizuku.txt"),
            Document("AndroidX and Compose", "Apache-2.0", "ui-licenses/apache.txt"),
            Document("Retrofit and OkHttp", "Apache-2.0", "ui-licenses/apache.txt"),
            Document("Gson", "Apache-2.0", "ui-licenses/apache.txt"),
            Document("Coil", "Apache-2.0", "ui-licenses/apache.txt"),
        )
        var selected by rememberSaveable { mutableIntStateOf(-1) }
        val current = documents.getOrNull(selected)
        val indexScroll = rememberScrollState()
        val goBack = { if (current == null) finish() else selected = -1 }
        BackHandler(current != null) { selected = -1 }
        val original = remember(current) {
            if (current == null) null else try {
                assets.open(current.asset).bufferedReader().use { it.readText() }
            } catch (_: IOException) { null }
        }
        Scaffold(topBar = {
            TopAppBar(
                title = { Text(current?.title ?: stringResource(R.string.license_documents_title)) },
                navigationIcon = {
                    IconButton(onClick = goBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.license_back_action))
                    }
                },
                actions = {
                    if (current != null && original != null) {
                        IconButton(onClick = {
                            getSystemService(ClipboardManager::class.java)
                                ?.setPrimaryClip(ClipData.newPlainText(current.title, original))
                        }) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.license_copy_action))
                        }
                    }
                },
            )
        }) { padding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (current == null) {
                    Column(
                        Modifier.widthIn(max = 656.dp).fillMaxWidth().verticalScroll(indexScroll)
                            .padding(start = 24.dp, top = 12.dp, end = 24.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Section(stringResource(R.string.license_app_section), documents.withIndex().filter { it.value.project }) { selected = it }
                        Section(stringResource(R.string.license_libraries_section), documents.withIndex().filterNot { it.value.project }) { selected = it }
                    }
                } else {
                    val body = remember(original) { original?.lineSequence()?.joinToString("\n") { it.trimStart() } }
                    key(selected) {
                        Column(
                            Modifier.widthIn(max = 656.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                                .padding(start = 24.dp, top = 12.dp, end = 24.dp, bottom = 32.dp),
                        ) {
                            Text(
                                current.title,
                                Modifier.padding(bottom = 12.dp).semantics { heading() },
                                style = MaterialTheme.typography.titleLarge,
                            )
                            if (body == null) {
                                Text(stringResource(R.string.license_cannot_read), style = MaterialTheme.typography.bodyLarge)
                            } else {
                                SelectionContainer { Text(body, style = MaterialTheme.typography.bodyLarge) }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun Section(title: String, entries: List<IndexedValue<Document>>, open: (Int) -> Unit) {
        if (entries.isEmpty()) return
        Column {
            Text(
                title,
                Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column {
                    entries.forEachIndexed { row, (index, document) ->
                        if (row > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        Surface(onClick = { open(index) }, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Column(
                                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(document.title, style = MaterialTheme.typography.titleMedium)
                                document.identifier?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
