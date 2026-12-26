package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lanka_score_prefs")

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val autoRefreshIntervalSec: Int = 30,
    val includeDomesticAndAgeGroups: Boolean = true,
    val lastSyncEpochMs: Long = 0L
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AUTO_REFRESH_SEC = intPreferencesKey("auto_refresh_sec")
        val INCLUDE_DOMESTIC = booleanPreferencesKey("include_domestic")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = runCatching {
                AppThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name)
            }.getOrDefault(AppThemeMode.SYSTEM),
            autoRefreshIntervalSec = prefs[Keys.AUTO_REFRESH_SEC] ?: 30,
            includeDomesticAndAgeGroups = prefs[Keys.INCLUDE_DOMESTIC] ?: true,
            lastSyncEpochMs = prefs[Keys.LAST_SYNC_MS] ?: 0L
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoRefreshInterval(seconds: Int) {
        context.dataStore.edit { it[Keys.AUTO_REFRESH_SEC] = seconds }
    }

    suspend fun setIncludeDomestic(include: Boolean) {
        context.dataStore.edit { it[Keys.INCLUDE_DOMESTIC] = include }
    }

    suspend fun setLastSyncTimestamp(epochMs: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_MS] = epochMs }
    }
}
