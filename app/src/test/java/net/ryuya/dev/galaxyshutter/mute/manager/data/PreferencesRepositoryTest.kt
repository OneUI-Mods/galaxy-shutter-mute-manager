package net.ryuya.dev.galaxyshutter.mute.manager.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PreferencesRepositoryTest {
    private class Store(private val failure: Exception? = null) : DataStore<Preferences> {
        private var preferences = emptyPreferences()
        override val data = flow {
            if (failure != null) throw failure
            emit(preferences)
        }

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            if (failure != null) throw failure
            preferences = transform(preferences)
            return preferences
        }
    }

    @Test
    fun readFailureFallsBackButFailedWriteIsReported() {
        val repository = PreferencesRepository(Store(IOException()))
        runBlocking {
            assertEquals(PreferencesRepository.DEFAULT_RELEASES_URL, repository.releasesUrl.first())
        }
        assertThrows(IOException::class.java) {
            runBlocking { repository.saveReleasesUrl("https://example.org/releases") }
        }
    }

    @Test
    fun cancellationAndProgrammingErrorsAreNotConvertedToDefaults() {
        for (failure in listOf(CancellationException(), IllegalStateException())) {
            val repository = PreferencesRepository(Store(failure))
            assertSame(failure, assertThrows(failure.javaClass) {
                runBlocking { repository.releasesUrl.first() }
            })
        }
    }

    @Test
    fun savedUrlMatchesTheNextReadIncludingMigration() = runBlocking {
        val repository = PreferencesRepository(Store())
        val custom = "https://example.org/releases"
        assertEquals(custom, repository.saveReleasesUrl(custom))
        assertEquals(custom, repository.releasesUrl.first())
        val previous = "https://api.github.com/repos/ryuya0124/galaxy-shutter-mute/releases/latest"
        assertEquals(PreferencesRepository.DEFAULT_RELEASES_URL, repository.saveReleasesUrl(previous))
        assertEquals(PreferencesRepository.DEFAULT_RELEASES_URL, repository.releasesUrl.first())
    }
}
