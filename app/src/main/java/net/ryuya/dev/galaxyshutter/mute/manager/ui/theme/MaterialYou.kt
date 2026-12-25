package net.ryuya.dev.galaxyshutter.mute.manager.ui.theme

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.os.Build
import android.os.UserManager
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
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import net.ryuya.dev.galaxyshutter.mute.manager.R

private fun uiPreferences(context: Context) =
    context.getSharedPreferences("app_ui", Context.MODE_PRIVATE)

/** 初回ロック解除までは、認証情報で保護された設定を開かない。 */
@Composable
internal fun rememberUserUnlocked(): Boolean {
    val context = LocalContext.current
    val users = remember(context) { context.getSystemService(UserManager::class.java) }
    var unlocked by remember(users) { mutableStateOf(users?.isUserUnlocked == true) }
    if (!unlocked) {
        DisposableEffect(context) {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    unlocked = users?.isUserUnlocked == true
                }
            }
            ContextCompat.registerReceiver(
                context, receiver, IntentFilter(Intent.ACTION_USER_UNLOCKED), ContextCompat.RECEIVER_NOT_EXPORTED,
            )
            unlocked = users?.isUserUnlocked == true
            onDispose { context.unregisterReceiver(receiver) }
        }
    }
    return unlocked
}

@Composable
internal fun rememberMaterialYouEnabled(unlocked: Boolean): Boolean {
    if (!unlocked || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    val context = LocalContext.current
    val preferences = remember(context) { uiPreferences(context) }
    var enabled by remember(preferences) { mutableStateOf(preferences.getBoolean("dynamic", true)) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "dynamic" || key == null) enabled = preferences.getBoolean("dynamic", true)
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return enabled
}

@Composable
internal fun MaterialYouCard(checked: Boolean) {
    val context = LocalContext.current
    val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .toggleable(checked, enabled = supported, role = Role.Switch) {
                    uiPreferences(context).edit { putBoolean("dynamic", it) }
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
