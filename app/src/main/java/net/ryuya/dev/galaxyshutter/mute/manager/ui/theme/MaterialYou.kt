package net.ryuya.dev.galaxyshutter.mute.manager.ui.theme

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import net.ryuya.dev.galaxyshutter.mute.manager.R

private fun uiPreferences(context: Context) =
    context.getSharedPreferences("app_ui", Context.MODE_PRIVATE)

internal fun isMaterialYouSupported() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

internal fun isMaterialYouEnabled(context: Context) =
    uiPreferences(context).getBoolean("dynamic", true)

internal fun setMaterialYouEnabled(context: Context, enabled: Boolean) {
    uiPreferences(context).edit { putBoolean("dynamic", enabled) }
}

// 別の画面で変更した場合も、表示中のテーマとスイッチに同じ値を反映する。
@Composable
internal fun rememberMaterialYouEnabled(): Boolean {
    val context = LocalContext.current
    var enabled by remember(context) { mutableStateOf(isMaterialYouEnabled(context)) }
    DisposableEffect(context) {
        val preferences = uiPreferences(context)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "dynamic" || key == null) enabled = isMaterialYouEnabled(context)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return enabled
}

@Composable
internal fun MaterialYouCard() {
    val context = LocalContext.current
    val supported = isMaterialYouSupported()
    val checked = supported && rememberMaterialYouEnabled()
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .toggleable(checked, enabled = supported, role = Role.Switch) {
                    setMaterialYouEnabled(context, it)
                }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.material_you), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(if (supported) R.string.material_you_description else R.string.material_you_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = checked, enabled = supported, onCheckedChange = null)
        }
    }
}
