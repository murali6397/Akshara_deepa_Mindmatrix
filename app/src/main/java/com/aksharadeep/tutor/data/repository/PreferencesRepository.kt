package com.aksharadeep.tutor.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_DONE  = booleanPreferencesKey("onboarding_done")
        val DARK_MODE        = booleanPreferencesKey("dark_mode")
        val DAILY_GOAL       = intPreferencesKey("daily_goal")
        val LAST_SYNC_MS     = longPreferencesKey("last_sync_ms")
        val STREAK_COUNT     = intPreferencesKey("streak_count")
        val LAST_STUDY_DATE  = stringPreferencesKey("last_study_date")
        val GUEST_MODE       = booleanPreferencesKey("guest_mode")
    }

    val onboardingDone: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[Keys.ONBOARDING_DONE] ?: false
    }

    val dailyGoal: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[Keys.DAILY_GOAL] ?: 3
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.ONBOARDING_DONE] = done
        }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.dataStore.edit { preferences ->
            preferences[Keys.DAILY_GOAL] = goal
        }
    }

    val lastSyncMs: Flow<Long> = context.dataStore.data.map { it[Keys.LAST_SYNC_MS] ?: 0L }
    val streakCount: Flow<Int> = context.dataStore.data.map { it[Keys.STREAK_COUNT] ?: 0 }
    val lastStudyDate: Flow<String> = context.dataStore.data.map { it[Keys.LAST_STUDY_DATE] ?: "" }

    val isGuestMode: Flow<Boolean> = context.dataStore.data.map { it[Keys.GUEST_MODE] ?: false }

    suspend fun setGuestMode(enabled: Boolean) = context.dataStore.edit { it[Keys.GUEST_MODE] = enabled }

    suspend fun setLastSyncMs(ts: Long) = context.dataStore.edit { it[Keys.LAST_SYNC_MS] = ts }

    suspend fun updateStudyStreak() {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = fmt.format(Date())
        val yesterday = fmt.format(Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.time)
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_STUDY_DATE] ?: ""
            when (last) {
                today     -> { /* already counted today */ }
                yesterday -> { prefs[Keys.STREAK_COUNT] = (prefs[Keys.STREAK_COUNT] ?: 0) + 1 }
                else      -> { prefs[Keys.STREAK_COUNT] = 1 }
            }
            if (last != today) prefs[Keys.LAST_STUDY_DATE] = today
        }
    }
}