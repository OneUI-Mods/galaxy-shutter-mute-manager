package net.ryuya.dev.galaxyshutter.mute.manager.data

import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InterruptedIOException
import org.junit.Assert.*
import org.junit.Test

class DownloadTransferTest {
    @Test
    fun truncatedBodiesDoNotLeaveAnInstallablePartialFile() {
        val pending = File.createTempFile("download-test", ".part")
        try {
            DownloadTransfer.write(ByteArrayInputStream(byteArrayOf(1, 2)), pending, 100, {}, {})
            fail("Incomplete body required")
        } catch (_: IOException) {}
        assertFalse(pending.exists())
    }

    @Test
    fun cancellationDeletesThePartialFileAndPropagates() {
        val pending = File.createTempFile("download-test", ".part")
        try {
            DownloadTransfer.write(
                ByteArrayInputStream(ByteArray(20000)),
                pending,
                -1,
                {},
                { throw InterruptedIOException("cancelled") },
            )
            fail("Cancellation required")
        } catch (_: InterruptedIOException) {}
        assertFalse(pending.exists())
    }

    @Test
    fun completeUnknownLengthBodyCanBePublished() {
        val pending = File.createTempFile("download-test", ".part")
        val bytes = byteArrayOf(1, 2, 3)
        val updates = mutableListOf<Float>()
        DownloadTransfer.write(ByteArrayInputStream(bytes), pending, -1, updates::add, {})
        assertEquals(listOf(0f, 1f), updates)
        assertArrayEquals(bytes, pending.readBytes())
        pending.delete()
    }

    @Test
    fun emptyBodyNeverSignalsASuccessfulDownload() {
        for (expected in listOf(-1L, 0L)) {
            val pending = File.createTempFile("download-test", ".part")
            val updates = mutableListOf<Float>()
            assertThrows(IOException::class.java) {
                DownloadTransfer.write(ByteArrayInputStream(byteArrayOf()), pending, expected, updates::add, {})
            }
            assertEquals(listOf(0f), updates)
            assertFalse(pending.exists())
        }
    }

    @Test
    fun progressRequiresTimeAndANewIntegerPercent() {
        val pending = File.createTempFile("download-test", ".part")
        val bytes = ByteArray(8192 * 400)
        val updates = mutableListOf<Pair<Long, Float>>()
        var now = 0L
        try {
            DownloadTransfer.write(
                ByteArrayInputStream(bytes), pending, bytes.size.toLong(),
                progress = { updates.add(now to it) },
                checkActive = { now += 5_000_000L },
                nanoTime = { now },
            )
            assertEquals(0f, updates.first().second)
            assertEquals(1f, updates.last().second)
            assertTrue(updates.size in 3..30)
            for ((previous, next) in updates.zipWithNext()) {
                assertTrue(next.second > previous.second)
                if (next.second < 1f) assertTrue(next.first - previous.first >= 75_000_000L)
            }

            updates.clear()
            DownloadTransfer.write(
                ByteArrayInputStream(bytes), pending, bytes.size.toLong(),
                progress = { updates.add(now to it) },
                checkActive = { now += 100_000_000L },
                nanoTime = { now },
            )
            assertEquals((0..100).map { it / 100f }, updates.map { it.second })
        } finally {
            pending.delete()
        }
    }

    @Test
    fun fastDownloadAlwaysReportsBothEndpointsAndTruncationNeverReportsCompletion() {
        val pending = File.createTempFile("download-test", ".part")
        val bytes = ByteArray(8192 * 32)
        val updates = mutableListOf<Float>()
        try {
            DownloadTransfer.write(
                ByteArrayInputStream(bytes), pending, bytes.size.toLong(), updates::add, {}, { 0L },
            )
            assertEquals(listOf(0f, 1f), updates)
            updates.clear()
            assertThrows(IOException::class.java) {
                DownloadTransfer.write(
                    ByteArrayInputStream(bytes), pending, bytes.size + 1L, updates::add, {}, { 0L },
                )
            }
            assertEquals(listOf(0f), updates)
            assertFalse(pending.exists())
        } finally {
            pending.delete()
        }
    }
}
