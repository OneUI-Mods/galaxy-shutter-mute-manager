package net.ryuya.dev.galaxyshutter.mute.manager.installer

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import java.io.File
import java.security.MessageDigest

internal object ShutterMutePackage {
    const val NAME = "net.ryuya.dev.galaxyshutter.mute"
    private val certificateSha256 =
        "5fcf43c524c48708405bd61f78300a91a4e10ca0ceebfe130c650c7d679f2da5".hexToByteArray()

    data class Version(
        val name: String?,
        val code: Long,
        val targetSdk: Int,
        val declaresWriteSecureSettings: Boolean,
    ) {
        val needsLegacyPermission get() = targetSdk <= 22 && declaresWriteSecureSettings
    }

    @Suppress("DEPRECATION")
    private val flags: Int
        get() = if (Build.VERSION.SDK_INT >= 28) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            PackageManager.GET_SIGNATURES
        }

    @Suppress("DEPRECATION")
    fun archive(manager: PackageManager, file: File): Version? =
        trustedVersion(manager.getPackageArchiveInfo(file.absolutePath, flags))

    @Suppress("DEPRECATION")
    fun installed(manager: PackageManager): Version? =
        try {
            trustedVersion(manager.getPackageInfo(NAME, flags or PackageManager.GET_PERMISSIONS))
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }

    @Suppress("DEPRECATION")
    private fun trustedVersion(info: PackageInfo?): Version? {
        if (info?.packageName != NAME) return null
        val app = info.applicationInfo ?: return null
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners
        } else {
            info.signatures
        } ?: return null
        val signer = signatures.singleOrNull() ?: return null
        val digest = MessageDigest.getInstance("SHA-256").digest(signer.toByteArray())
        if (!digest.contentEquals(certificateSha256)) return null
        return Version(
            info.versionName,
            PackageInfoCompat.getLongVersionCode(info),
            app.targetSdkVersion,
            info.requestedPermissions?.contains(android.Manifest.permission.WRITE_SECURE_SETTINGS) == true,
        )
    }
}

internal fun needsLegacyInstallOption(deviceSdk: Int, targetSdk: Int): Boolean =
    deviceSdk >= 34 && targetSdk < if (deviceSdk >= 35) 24 else 23
