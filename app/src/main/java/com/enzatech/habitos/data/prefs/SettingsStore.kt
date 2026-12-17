package com.enzatech.habitos.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class AccentKey {
    INDIGO,
    TEAL,
    ROSE,
    AMBER,
    SAGE,
    SLATE,
}

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentKey: AccentKey = AccentKey.INDIGO,
    val bufferMultiplier: Float = 1.5f,
    val reminderLeadMin: Int = 10,
    val onboardingDone: Boolean = false,
    val reminderPermissionAsked: Boolean = false,
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "habitos_settings",
)

/**
 * Preferences DataStore wrapper for user settings.
 */
class SettingsStore(private val context: Context) {
    private object Keys {
        val themeMode = stringPreferencesKey("themeMode")
        val accentKey = stringPreferencesKey("accentKey")
        val bufferMultiplier = floatPreferencesKey("bufferMultiplier")
        val reminderLeadMin = intPreferencesKey("reminderLeadMin")
        val onboardingDone = booleanPreferencesKey("onboardingDone")
        val reminderPermissionAsked = booleanPreferencesKey("reminderPermissionAsked")
    }

    val settings: Flow<UserSettings> = context.settingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserSettings(
                themeMode = prefs[Keys.themeMode]
                    ?.let { raw -> ThemeMode.entries.firstOrNull { it.name == raw } }
                    ?: ThemeMode.SYSTEM,
                accentKey = prefs[Keys.accentKey]
                    ?.let { raw -> AccentKey.entries.firstOrNull { it.name == raw } }
                    ?: AccentKey.INDIGO,
                bufferMultiplier = prefs[Keys.bufferMultiplier] ?: 1.5f,
                reminderLeadMin = prefs[Keys.reminderLeadMin] ?: 10,
                onboardingDone = prefs[Keys.onboardingDone] ?: false,
                reminderPermissionAsked = prefs[Keys.reminderPermissionAsked] ?: false,
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setAccentKey(key: AccentKey) {
        context.settingsDataStore.edit { it[Keys.accentKey] = key.name }
    }

    suspend fun setBufferMultiplier(multiplier: Float) {
        context.settingsDataStore.edit { it[Keys.bufferMultiplier] = multiplier }
    }

    suspend fun setReminderLeadMin(minutes: Int) {
        context.settingsDataStore.edit { it[Keys.reminderLeadMin] = minutes }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.settingsDataStore.edit { it[Keys.onboardingDone] = done }
    }

    suspend fun setReminderPermissionAsked(asked: Boolean) {
        context.settingsDataStore.edit { it[Keys.reminderPermissionAsked] = asked }
    }

    suspend fun restoreAll(userSettings: UserSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.themeMode] = userSettings.themeMode.name
            prefs[Keys.accentKey] = userSettings.accentKey.name
            prefs[Keys.bufferMultiplier] = userSettings.bufferMultiplier
            prefs[Keys.reminderLeadMin] = userSettings.reminderLeadMin
            prefs[Keys.onboardingDone] = userSettings.onboardingDone
            prefs[Keys.reminderPermissionAsked] = userSettings.reminderPermissionAsked
        }
    }
}
