package net.ryuya.dev.galaxyshutter.mute.manager.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "manager_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

internal class PreferencesRepository(private val store: DataStore<Preferences>) {
    constructor(context: Context) : this(context.dataStore)

    companion object {
        private val GITHUB_RELEASES_URL_KEY = stringPreferencesKey("github_releases_url")
        private const val OLD_DEFAULT_RELEASES_URL =
            "https://api.github.com/repos/ryuya0124/galaxy-shutter-mute/releases/latest"

        const val DEFAULT_RELEASES_URL =
            "https://api.github.com/repos/OneUI-Mods/galaxy-shutter-mute/releases"
    }

    private fun source(preferences: Preferences): String =
        preferences[GITHUB_RELEASES_URL_KEY]?.takeUnless { it == OLD_DEFAULT_RELEASES_URL }
            ?: DEFAULT_RELEASES_URL

    val releasesUrl: Flow<String> = store.data.map(::source).catch { error ->
        if (error is IOException) emit(DEFAULT_RELEASES_URL) else throw error
    }

    /** 保存が確定した設定から、読み込み時と同じ規則で配布元を返す。 */
    suspend fun saveReleasesUrl(url: String): String =
        source(store.edit { it[GITHUB_RELEASES_URL_KEY] = url })
}
