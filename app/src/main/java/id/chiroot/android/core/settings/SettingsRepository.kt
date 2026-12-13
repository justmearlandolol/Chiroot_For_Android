package id.chiroot.android.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import id.chiroot.android.core.model.PlaybackPreferences
import id.chiroot.android.core.model.PlayerMode
import id.chiroot.android.core.model.ThemeMode
import id.chiroot.android.core.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "chiroot_preferences")

/**
 * Local-only user preferences. Stored on-device via DataStore; this never
 * touches Supabase, the website backend, or any network endpoint.
 */
interface SettingsRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setPlayerMode(mode: PlayerMode)

    suspend fun setCoverArtInPlayer(enabled: Boolean)

    suspend fun setAutoPlay(enabled: Boolean)

    suspend fun setDisablePreloader(disabled: Boolean)
}

class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val preferences: Flow<UserPreferences> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { prefs ->
            UserPreferences(
                themeMode = prefs[KEY_THEME_MODE]?.let { stored ->
                    runCatching { ThemeMode.valueOf(stored) }.getOrDefault(ThemeMode.Dark)
                } ?: ThemeMode.Dark,
                playback = id.chiroot.android.core.model.PlaybackPreferences(
                    playerMode = prefs[KEY_PLAYER_MODE]?.let { stored ->
                        runCatching { PlayerMode.valueOf(stored) }.getOrDefault(PlayerMode.CoverArt)
                    } ?: PlayerMode.CoverArt,
                    coverArtInPlayer = prefs[KEY_COVER_ART_IN_PLAYER] ?: true,
                    autoPlay = prefs[KEY_AUTO_PLAY] ?: true,
                    disablePreloader = prefs[KEY_DISABLE_PRELOADER] ?: false,
                ),
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[KEY_THEME_MODE] = mode.name }
    }

    override suspend fun setPlayerMode(mode: PlayerMode) {
        dataStore.edit { it[KEY_PLAYER_MODE] = mode.name }
    }

    override suspend fun setCoverArtInPlayer(enabled: Boolean) {
        dataStore.edit { it[KEY_COVER_ART_IN_PLAYER] = enabled }
    }

    override suspend fun setAutoPlay(enabled: Boolean) {
        dataStore.edit { it[KEY_AUTO_PLAY] = enabled }
    }

    override suspend fun setDisablePreloader(disabled: Boolean) {
        dataStore.edit { it[KEY_DISABLE_PRELOADER] = disabled }
    }

    companion object {
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_PLAYER_MODE = stringPreferencesKey("player_mode")
        private val KEY_COVER_ART_IN_PLAYER = booleanPreferencesKey("cover_art_in_player")
        private val KEY_AUTO_PLAY = booleanPreferencesKey("auto_play")
        private val KEY_DISABLE_PRELOADER = booleanPreferencesKey("disable_preloader")

        fun create(context: Context): DataStoreSettingsRepository =
            DataStoreSettingsRepository(context.applicationContext.dataStore)
    }
}
