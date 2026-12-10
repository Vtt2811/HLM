package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.herbaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "herbadesk_prefs"
)

data class AppPreferences(
    val languageCode: String = "en",
    val currencySymbol: String = "₹",
    val largeText: Boolean = false,
    val highContrast: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val ownerName: String = "",
    val lastBackupMillis: Long = 0L
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val CURRENCY = stringPreferencesKey("currency_symbol")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val OWNER_NAME = stringPreferencesKey("owner_name")
        val LAST_BACKUP = longPreferencesKey("last_backup_millis")
    }

    val preferencesFlow: Flow<AppPreferences> = context.herbaDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: AppThemeMode.LIGHT.name
        val themeMode = runCatching { AppThemeMode.valueOf(themeStr) }.getOrDefault(AppThemeMode.LIGHT)
        AppPreferences(
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            currencySymbol = prefs[Keys.CURRENCY] ?: "₹",
            largeText = prefs[Keys.LARGE_TEXT] ?: false,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            themeMode = themeMode,
            ownerName = prefs[Keys.OWNER_NAME] ?: "",
            lastBackupMillis = prefs[Keys.LAST_BACKUP] ?: 0L
        )
    }

    suspend fun setLanguage(code: String) {
        context.herbaDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setCurrency(symbol: String) {
        context.herbaDataStore.edit { it[Keys.CURRENCY] = symbol }
    }

    suspend fun setLargeText(enabled: Boolean) {
        context.herbaDataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.herbaDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.herbaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setOwnerName(name: String) {
        context.herbaDataStore.edit { it[Keys.OWNER_NAME] = name.trim() }
    }

    suspend fun setLastBackupMillis(timestamp: Long) {
        context.herbaDataStore.edit { it[Keys.LAST_BACKUP] = timestamp }
    }
}
