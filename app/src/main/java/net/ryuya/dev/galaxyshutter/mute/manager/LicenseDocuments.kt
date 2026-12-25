package net.ryuya.dev.galaxyshutter.mute.manager

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.ryuya.dev.galaxyshutter.mute.manager.ui.theme.ManagerTheme

private const val EXTRA_DYNAMIC_COLOR = "dynamic_color"

@Composable
internal fun LicenseDocumentsButton(dynamicColor: Boolean) {
    val context = LocalContext.current
    TextButton(onClick = {
        val intent = Intent(context, LicenseDocumentsActivity::class.java)
            .putExtra(EXTRA_DYNAMIC_COLOR, dynamicColor)
        context.startActivity(intent)
    }) {
        Text(stringResource(R.string.license_documents_title))
    }
}

private data class Document(
    val title: String,
    val id: String,
    val license: String,
    val asset: String,
    val version: String = "",
    val project: Boolean = false,
)

class LicenseDocumentsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val dynamicColor = intent.getBooleanExtra(EXTRA_DYNAMIC_COLOR, false)
        setContent {
            ManagerTheme(dynamicColor = dynamicColor) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Box(contentAlignment = Alignment.TopCenter) { Reader() }
                }
            }
        }
    }

    private fun documents() = listOf(
        Document(
            getString(R.string.app_name), packageName, "MIT", "ui-licenses/project.txt",
            packageManager.getPackageInfo(packageName, 0).versionName.orEmpty(), project = true,
        ),
        Document("Shizuku API", "dev.rikka.shizuku:api", "MIT", "ui-licenses/shizuku.txt", "13.1.5"),
        Document("AndroidX and Compose", "androidx · androidx.compose", "Apache-2.0", "ui-licenses/apache.txt"),
        Document("Retrofit and OkHttp", "com.squareup.retrofit2:retrofit · com.squareup.okhttp3:okhttp", "Apache-2.0", "ui-licenses/apache.txt"),
        Document("Gson", "com.google.code.gson:gson", "Apache-2.0", "ui-licenses/apache.txt"),
    )

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun Reader() {
        val documents by produceState<List<Document>>(emptyList()) {
            value = withContext(Dispatchers.IO) { documents() }
        }
        val focus = LocalFocusManager.current
        var selected by rememberSaveable { mutableStateOf<String?>(null) }
        var query by rememberSaveable { mutableStateOf("") }
        val current = documents.firstOrNull { it.id == selected }
        val indexScroll = rememberScrollState()
        val goBack = { if (current == null) finish() else selected = null }
        BackHandler(enabled = current != null) { selected = null }
        val body = remember(current) {
            current?.let {
                try {
                    assets.open(it.asset).bufferedReader().use { reader -> reader.readText() }
                } catch (_: IOException) {
                    null
                }
            }
        }
        Scaffold(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().imePadding(),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            current?.title ?: stringResource(R.string.license_documents_title),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = goBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.license_back_action))
                        }
                    },
                    actions = {
                        if (current != null && body != null) {
                            IconButton(onClick = {
                                val clipboard = getSystemService(ClipboardManager::class.java) ?: return@IconButton
                                clipboard.setPrimaryClip(ClipData.newPlainText(current.title, body))
                                Toast.makeText(this@LicenseDocumentsActivity, R.string.license_copied, Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(painterResource(R.drawable.ic_content_copy), stringResource(R.string.license_copy_action))
                            }
                        }
                    },
                )
            },
        ) { padding ->
            val scroll = if (current == null) indexScroll else rememberScrollState()
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(scroll)
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (documents.isEmpty()) {
                    CircularProgressIndicator()
                } else if (current == null) {
                    Catalog(documents, query, { query = it }) {
                        focus.clearFocus()
                        selected = it.id
                    }
                } else {
                    Detail(current, body)
                }
            }
        }
    }
}

@Composable
private fun Catalog(documents: List<Document>, query: String, update: (String) -> Unit, open: (Document) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Text(
        stringResource(R.string.license_summary, documents.size),
        Modifier.padding(horizontal = 8.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
    )
    if (documents.size >= 4) {
        TextField(
            value = query,
            onValueChange = update,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerHigh,
                unfocusedContainerColor = colors.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            placeholder = { Text(stringResource(R.string.legal_search)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { update("") }) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.legal_clear))
                    }
                }
            },
        )
    }
    val needle = query.trim()
    val matches = documents.filter { doc ->
        listOf(doc.title, doc.license, doc.id, doc.version).any { it.contains(needle, ignoreCase = true) }
    }
    if (matches.isEmpty()) {
        Text(
            stringResource(R.string.legal_no_results),
            Modifier.fillMaxWidth().padding(vertical = 32.dp),
            textAlign = TextAlign.Center,
            color = colors.onSurfaceVariant,
        )
    }
    val (app, libraries) = matches.partition { it.project }
    Section(stringResource(R.string.license_app_section), app, open)
    Section(stringResource(R.string.license_libraries_section), libraries, open)
}

@Composable
private fun Section(title: String, entries: List<Document>, open: (Document) -> Unit) {
    if (entries.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    Column {
        Text(
            title,
            Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() },
            style = MaterialTheme.typography.titleSmall,
            color = colors.primary,
        )
        Surface(shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow) {
            Column {
                entries.forEachIndexed { row, document ->
                    if (row > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    Surface(onClick = { open(document) }, color = colors.surfaceContainerLow) {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(document.title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                Metadata(document, detail = false)
                            }
                            Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(20.dp), tint = colors.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Metadata(document: Document, detail: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (detail) colors.primaryContainer else colors.secondaryContainer,
            contentColor = if (detail) colors.onPrimaryContainer else colors.onSecondaryContainer,
        ) {
            Text(
                document.license,
                Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
            )
        }
        if (document.version.isNotBlank()) {
            Text(document.version, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun Detail(document: Document, body: String?) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                document.title,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            Metadata(document, detail = true)
            Text(document.id, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        SelectionContainer(Modifier.padding(16.dp)) {
            Text(
                body ?: stringResource(R.string.license_cannot_read),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurface,
            )
        }
    }
}
