package net.ryuya.dev.galaxyshutter.mute.manager.data

import java.io.File
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TemporaryApkTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun cancellingAfterDownloadOnlyDeletesTheOwnedFile() = runBlocking {
        val staged = CompletableDeferred<File>()
        val install = launch {
            withTemporaryApk(folder.root) { file ->
                file.writeBytes(byteArrayOf(1, 2))
                staged.complete(file)
                awaitCancellation()
            }
        }
        val first = staged.await()
        withTemporaryApk(folder.root) { second ->
            assertNotEquals(first, second)
            assertTrue(first.exists())
            install.cancelAndJoin()
            assertFalse(first.exists())
            assertTrue(second.exists())
        }
        assertEquals(0, folder.root.listFiles()!!.size)
    }

    @Test
    fun installationFailureDeletesTheDownloadedApk() {
        assertThrows(IOException::class.java) {
            runBlocking {
                withTemporaryApk(folder.root) { file ->
                    file.writeBytes(byteArrayOf(1, 2))
                    throw IOException("Install failed")
                }
            }
        }
        assertEquals(0, folder.root.listFiles()!!.size)
    }
}
