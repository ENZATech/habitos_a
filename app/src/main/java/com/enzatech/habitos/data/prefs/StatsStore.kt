package com.enzatech.habitos.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

data class UserStats(
    val xp: Int = 0,
    val streak: Int = 0,
    val freezeTokens: Int = 0,
    val lastSuccessEpochDay: Long? = null,
    val badDayEpochDay: Long? = null,
    val achievements: Set<String> = emptySet(),
    val frozenEpochDays: Set<Long> = emptySet(),
    val freshStartEpochDay: Long? = null,
)

private val Context.statsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "habitos_stats",
)

/**
 * Preferences DataStore wrapper for XP, streaks, recovery mode flags, and achievements.
 */
class StatsStore(private val context: Context) {
    private object Keys {
        val xp = intPreferencesKey("xp")
        val streak = intPreferencesKey("streak")
        val freezeTokens = intPreferencesKey("freezeTokens")
        val lastSuccessEpochDay = longPreferencesKey("lastSuccessEpochDay")
        val badDayEpochDay = longPreferencesKey("badDayEpochDay")
        val achievements = stringSetPreferencesKey("achievements")
        val frozenEpochDays = stringSetPreferencesKey("frozenEpochDays")
        val freshStartEpochDay = longPreferencesKey("freshStartEpochDay")
    }

    val stats: Flow<UserStats> = context.statsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            UserStats(
                xp = prefs[Keys.xp] ?: 0,
                streak = prefs[Keys.streak] ?: 0,
                freezeTokens = prefs[Keys.freezeTokens] ?: 0,
                lastSuccessEpochDay = prefs[Keys.lastSuccessEpochDay],
                badDayEpochDay = prefs[Keys.badDayEpochDay],
                achievements = prefs[Keys.achievements] ?: emptySet(),
                frozenEpochDays = prefs[Keys.frozenEpochDays]
                    ?.mapNotNull { it.toLongOrNull() }
                    ?.toSet()
                    ?: emptySet(),
                freshStartEpochDay = prefs[Keys.freshStartEpochDay],
            )
        }

    suspend fun updateStats(transform: (UserStats) -> UserStats) {
        context.statsDataStore.edit { prefs ->
            val current = UserStats(
                xp = prefs[Keys.xp] ?: 0,
                streak = prefs[Keys.streak] ?: 0,
                freezeTokens = prefs[Keys.freezeTokens] ?: 0,
                lastSuccessEpochDay = prefs[Keys.lastSuccessEpochDay],
                badDayEpochDay = prefs[Keys.badDayEpochDay],
                achievements = prefs[Keys.achievements] ?: emptySet(),
                frozenEpochDays = prefs[Keys.frozenEpochDays]
                    ?.mapNotNull { it.toLongOrNull() }
                    ?.toSet()
                    ?: emptySet(),
                freshStartEpochDay = prefs[Keys.freshStartEpochDay],
            )
            val updated = transform(current)
            prefs[Keys.xp] = updated.xp
            prefs[Keys.streak] = updated.streak
            prefs[Keys.freezeTokens] = updated.freezeTokens
            if (updated.lastSuccessEpochDay != null) {
                prefs[Keys.lastSuccessEpochDay] = updated.lastSuccessEpochDay
            } else {
                prefs.remove(Keys.lastSuccessEpochDay)
            }
            if (updated.badDayEpochDay != null) {
                prefs[Keys.badDayEpochDay] = updated.badDayEpochDay
            } else {
                prefs.remove(Keys.badDayEpochDay)
            }
            prefs[Keys.achievements] = updated.achievements
            prefs[Keys.frozenEpochDays] = updated.frozenEpochDays.map { it.toString() }.toSet()
            if (updated.freshStartEpochDay != null) {
                prefs[Keys.freshStartEpochDay] = updated.freshStartEpochDay
            } else {
                prefs.remove(Keys.freshStartEpochDay)
            }
        }
    }

    suspend fun setBadDayEpochDay(epochDay: Long?) {
        updateStats { it.copy(badDayEpochDay = epochDay) }
    }

    suspend fun restoreAll(userStats: UserStats) {
        updateStats { userStats }
    }
}
