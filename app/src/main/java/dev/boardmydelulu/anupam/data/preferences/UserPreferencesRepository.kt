package dev.boardmydelulu.anupam.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dev.boardmydelulu.anupam.data.model.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.boardDataStore: DataStore<Preferences> by preferencesDataStore(name = "boardmydelulu_store")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode_v3")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val BATTERY_SAVER_MODE = booleanPreferencesKey("battery_saver_mode")
        val BACKGROUND_PLAYBACK = booleanPreferencesKey("background_playback")
        val HAS_ASKED_NOTIF = booleanPreferencesKey("has_asked_notif")
        val REGION_CODE = stringPreferencesKey("region_code")
    }

    private val legacyPrefs by lazy {
        context.getSharedPreferences("boardmydelulu_prefs", Context.MODE_PRIVATE)
    }

    val appPreferences: Flow<AppPreferences> = context.boardDataStore.data.map { prefs ->
        AppPreferences(
            themeMode = prefs[Keys.THEME_MODE] ?: "LIGHT",
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            batterySaverMode = prefs[Keys.BATTERY_SAVER_MODE] ?: false,
            backgroundPlayback = prefs[Keys.BACKGROUND_PLAYBACK] ?: true,
            hasAskedNotifPermission = prefs[Keys.HAS_ASKED_NOTIF] ?: false,
            regionCode = prefs[Keys.REGION_CODE] ?: legacyPrefs.getString("region_code", "global") ?: "global"
        )
    }

    suspend fun setThemeMode(mode: String) {
        context.boardDataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.boardDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setBatterySaverMode(enabled: Boolean) {
        context.boardDataStore.edit { it[Keys.BATTERY_SAVER_MODE] = enabled }
    }

    suspend fun setBackgroundPlayback(enabled: Boolean) {
        context.boardDataStore.edit { it[Keys.BACKGROUND_PLAYBACK] = enabled }
    }

    suspend fun markNotifPermissionAsked() {
        context.boardDataStore.edit { it[Keys.HAS_ASKED_NOTIF] = true }
    }

    suspend fun setRegionCode(code: String) {
        context.boardDataStore.edit { it[Keys.REGION_CODE] = code }
    }
}
