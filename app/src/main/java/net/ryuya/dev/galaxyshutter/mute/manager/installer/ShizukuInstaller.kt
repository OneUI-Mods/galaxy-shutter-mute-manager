package net.ryuya.dev.galaxyshutter.mute.manager.installer

import android.os.Build
import android.os.Process as AndroidProcess
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import net.ryuya.dev.galaxyshutter.mute.manager.process.CommandOutput
import rikka.shizuku.Shizuku

/** 現在の Android ユーザーに対して、署名を検証済みの本体だけを導入する。 */
internal object ShizukuInstaller {
    private val userId = (AndroidProcess.myUid() / 100_000).toString()

    /** コマンドと各引数を配列で渡し、シェルによる再解釈を避ける。 */
    private fun newProcess(arguments: Array<String>): Process {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java,
        )
        method.isAccessible = true
        return method.invoke(null, arguments, null, null) as Process
    }

    suspend fun installApk(apkFile: File, targetSdk: Int): InstallResult =
        runCommand {
            val arguments = buildList {
                addAll(listOf("pm", "install", "--user", userId))
                if (needsLegacyInstallOption(Build.VERSION.SDK_INT, targetSdk)) {
                    add("--bypass-low-target-sdk-block")
                }
                addAll(listOf("-r", "-S", apkFile.length().toString()))
            }
            apkFile.inputStream().use { input ->
                CommandOutput.collect(
                    newProcess(arguments.toTypedArray()),
                    60_000,
                    131_072,
                    separateError = true,
                    input = input,
                )
            }
        }

    /** 旧版で対象権限を宣言している場合だけ付与する。 */
    suspend fun grantWriteSecureSettings(version: ShutterMutePackage.Version): InstallResult {
        if (!version.needsLegacyPermission) return InstallResult.Success
        return runCommand {
            val arguments = arrayOf(
                "pm", "grant", "--user", userId, ShutterMutePackage.NAME,
                android.Manifest.permission.WRITE_SECURE_SETTINGS,
            )
            CommandOutput.collect(newProcess(arguments), 20_000, 131_072, separateError = true)
        }
    }

    private suspend fun runCommand(command: () -> CommandOutput.Result): InstallResult =
        runInterruptible(Dispatchers.IO) {
            try {
                val result = command()
                when {
                    result.code == 0 -> InstallResult.Success
                    "INSTALL_FAILED_TEST_ONLY" in result.text ->
                        InstallResult.Failure("テスト用 APK のためインストールできません。配布用 APK を選択してください。")
                    else -> InstallResult.Failure(result.text.trim())
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (interrupted: InterruptedException) {
                throw interrupted
            } catch (error: Exception) {
                InstallResult.Failure(error.localizedMessage.orEmpty())
            }
        }
}

sealed class InstallResult {
    object Success : InstallResult()
    data class Failure(val message: String) : InstallResult()
}
