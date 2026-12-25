package net.ryuya.dev.galaxyshutter.mute.manager.process

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorCompletionService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicReference

/** 標準入出力と終了待ちに共通の期限を設け、取得する出力のサイズを制限する。 */
internal object CommandOutput {
    data class Result(val code: Int, val text: String)

    fun collect(
        process: Process,
        timeoutMillis: Long,
        maximumBytes: Int,
        separateError: Boolean = false,
        input: InputStream? = null,
    ): Result {
        require(timeoutMillis in 1..120_000 && maximumBytes in 1..8_388_608)
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis)
        val io = Executors.newCachedThreadPool { task ->
            Thread(task, "CommandOutput").apply { isDaemon = true }
        }
        val tasks = ExecutorCompletionService<Unit>(io)
        var taskCount = 0
        fun submit(block: () -> Unit) {
            tasks.submit(Callable(block))
            taskCount++
        }
        val exitCode = AtomicReference<Int?>()
        var stdout = ByteArray(0)
        var stderr = ByteArray(0)
        try {
            submit { stdout = read(process.inputStream, maximumBytes) }
            if (separateError) {
                submit { stderr = read(process.errorStream, maximumBytes) }
            }
            submit {
                // 入力がない場合も、リモートの標準入力を閉じる処理はブロックし得る。
                if (input == null) process.outputStream.close()
                else input.use { source -> process.outputStream.use { source.copyTo(it) } }
            }
            // Shizuku では時間指定の waitFor が実行中の exitValue を呼び、例外になる場合がある。
            submit { exitCode.set(process.waitFor()) }

            repeat(taskCount) {
                val remaining = deadline - System.nanoTime()
                if (remaining <= 0) throw TimeoutException()
                val completed = tasks.poll(remaining, TimeUnit.NANOSECONDS) ?: throw TimeoutException()
                completed.get()
            }
            if (stdout.size + stderr.size > maximumBytes)
                throw IOException("Command output too large")
            return Result(
                checkNotNull(exitCode.get()),
                String(stdout, Charsets.UTF_8) +
                    if (stderr.isEmpty()) "" else "\n" + String(stderr, Charsets.UTF_8),
            )
        } catch (error: ExecutionException) {
            throw IOException("Command I/O failed", error.cause)
        } catch (error: TimeoutException) {
            throw IOException("Command timed out", error)
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
            throw error
        } finally {
            try {
                if (exitCode.get() == null) process.destroyForcibly()
            } catch (_: Exception) {
                // 終了処理中に接続が切れても、元の失敗理由を保持する。
            } finally {
                io.shutdownNow()
            }
        }
    }

    private fun read(stream: InputStream, maximumBytes: Int): ByteArray = stream.use { input ->
        val bytes = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (bytes.size() + count > maximumBytes) throw IOException("Command output too large")
            bytes.write(buffer, 0, count)
        }
        bytes.toByteArray()
    }
}
