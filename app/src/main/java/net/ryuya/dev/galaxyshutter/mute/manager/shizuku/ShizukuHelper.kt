package net.ryuya.dev.galaxyshutter.mute.manager.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

enum class ShizukuState {
    Checking,
    Ready,
    NotRunning,
    UnsupportedVersion,
    PermissionRequired,
    Denied,
    PermanentlyDenied,
}

internal object ShizukuHelper {
    const val PACKAGE_NAME = "moe.shizuku.privileged.api"
    const val REQUEST_CODE = 2001

    /** 再リクエストできない場合は、Shizuku アプリの許可設定へ案内する。 */
    fun state(denied: Boolean = false): ShizukuState =
        try {
            when {
                !Shizuku.pingBinder() -> ShizukuState.NotRunning
                Shizuku.isPreV11() -> ShizukuState.UnsupportedVersion
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> ShizukuState.Ready
                Shizuku.shouldShowRequestPermissionRationale() -> ShizukuState.PermanentlyDenied
                denied -> ShizukuState.Denied
                else -> ShizukuState.PermissionRequired
            }
        } catch (_: Exception) {
            ShizukuState.NotRunning
        }

    fun requestShizukuPermission(): ShizukuState {
        val current = state()
        if (current != ShizukuState.PermissionRequired) return current
        return try {
            Shizuku.requestPermission(REQUEST_CODE)
            current
        } catch (_: Exception) {
            ShizukuState.NotRunning
        }
    }
}
