package com.android.demo.campusstart.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "campusstart_prefs")

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class UserPreferences(
    val activeUniversityId: String = DEFAULT_DEMO_UNIVERSITY_ID,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val highContrast: Boolean = false,
    val fontScaleMultiplier: Float = 1.0f,
    val languageCode: String = "en",
    val isDemoMode: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val lastSyncMillis: Long = 0L
) {
    companion object {
        const val DEFAULT_DEMO_UNIVERSITY_ID = "demo-aurora-tech"
    }
}

@Singleton
class UserPreferencesManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private object Keys {
        val ACTIVE_UNIVERSITY_ID = stringPreferencesKey("active_university_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val IS_DEMO_MODE = booleanPreferencesKey("is_demo_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            activeUniversityId = prefs[Keys.ACTIVE_UNIVERSITY_ID]
                ?: UserPreferences.DEFAULT_DEMO_UNIVERSITY_ID,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            fontScaleMultiplier = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.4f),
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            isDemoMode = prefs[Keys.IS_DEMO_MODE] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L
        )
    }

    suspend fun setActiveUniversityId(universityId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_UNIVERSITY_ID] = universityId }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setFontScale(multiplier: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = multiplier.coerceIn(0.85f, 1.4f) }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setDemoMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IS_DEMO_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun updateLastSyncMillis(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_MILLIS] = timestamp }
    }
}
