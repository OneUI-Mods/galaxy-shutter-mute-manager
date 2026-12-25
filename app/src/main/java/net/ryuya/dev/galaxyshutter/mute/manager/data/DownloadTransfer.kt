package net.ryuya.dev.galaxyshutter.mute.manager.data

import java.io.File
import java.io.IOException
import java.io.InputStream

/** サイズを検証し、不完全なファイルを残さない。 */
internal object DownloadTransfer {
    const val MAX_BYTES = 512L * 1024 * 1024
    private const val PROGRESS_INTERVAL_NANOS = 75_000_000L

    fun write(
        input: InputStream,
        pending: File,
        expected: Long,
        progress: (Float) -> Unit,
        checkActive: () -> Unit,
        nanoTime: () -> Long = System::nanoTime,
    ) {
        var complete = false
        try {
            if (expected > MAX_BYTES) throw IOException("Download too large")
            var total = 0L
            var lastPercent = 0
            checkActive()
            progress(0f)
            var lastUpdate = nanoTime()
            pending.outputStream().use { output ->
                val buffer = ByteArray(8192)
                while (true) {
                    checkActive()
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > MAX_BYTES || expected >= 0 && total > expected)
                        throw IOException("Unexpected download size")
                    output.write(buffer, 0, count)
                    if (expected <= 0) continue
                    val percent = (total * 100 / expected).toInt()
                    if (percent <= lastPercent || percent == 100) continue
                    val now = nanoTime()
                    if (now - lastUpdate >= PROGRESS_INTERVAL_NANOS) {
                        lastPercent = percent
                        lastUpdate = now
                        progress(percent / 100f)
                    }
                }
            }
            checkActive()
            if (total == 0L || expected >= 0 && total != expected) throw IOException("Incomplete download")
            // 長さが不明な場合も、書き込みとサイズ検証の完了後にだけ 100% を通知する。
            progress(1f)
            complete = true
        } finally {
            if (!complete) pending.delete()
        }
    }
}
