package ru.flaf1x.bplog.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    private val CONFIRM_DELETE_KEY = booleanPreferencesKey("confirm_delete")
    private val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")
    private val NOTIFICATION_HOUR_KEY = intPreferencesKey("notification_hour")
    private val NOTIFICATION_MINUTE_KEY = intPreferencesKey("notification_minute")
    
    private val MORNING_ENABLED_KEY = booleanPreferencesKey("morning_enabled")
    private val MORNING_HOUR_KEY = intPreferencesKey("morning_hour")
    private val MORNING_MINUTE_KEY = intPreferencesKey("morning_minute")

    private val DAY_ENABLED_KEY = booleanPreferencesKey("day_enabled")
    private val DAY_HOUR_KEY = intPreferencesKey("day_hour")
    private val DAY_MINUTE_KEY = intPreferencesKey("day_minute")

    private val EVENING_ENABLED_KEY = booleanPreferencesKey("evening_enabled")
    private val EVENING_HOUR_KEY = intPreferencesKey("evening_hour")
    private val EVENING_MINUTE_KEY = intPreferencesKey("evening_minute")

    private val USE_SIMPLE_LABELS_KEY = booleanPreferencesKey("use_simple_labels")

    val confirmDelete: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[CONFIRM_DELETE_KEY] ?: true // Default to true
        }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] ?: false
        }

    val notificationTime: Flow<Pair<Int, Int>> = context.dataStore.data
        .map { preferences ->
            val hour = preferences[NOTIFICATION_HOUR_KEY] ?: 9
            val minute = preferences[NOTIFICATION_MINUTE_KEY] ?: 0
            hour to minute
        }

    val morningReminder: Flow<Triple<Boolean, Int, Int>> = context.dataStore.data
        .map { preferences ->
            Triple(
                preferences[MORNING_ENABLED_KEY] ?: false,
                preferences[MORNING_HOUR_KEY] ?: 9,
                preferences[MORNING_MINUTE_KEY] ?: 0
            )
        }

    val dayReminder: Flow<Triple<Boolean, Int, Int>> = context.dataStore.data
        .map { preferences ->
            Triple(
                preferences[DAY_ENABLED_KEY] ?: false,
                preferences[DAY_HOUR_KEY] ?: 14,
                preferences[DAY_MINUTE_KEY] ?: 0
            )
        }

    val eveningReminder: Flow<Triple<Boolean, Int, Int>> = context.dataStore.data
        .map { preferences ->
            Triple(
                preferences[EVENING_ENABLED_KEY] ?: false,
                preferences[EVENING_HOUR_KEY] ?: 20,
                preferences[EVENING_MINUTE_KEY] ?: 0
            )
        }

    val useSimpleLabels: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[USE_SIMPLE_LABELS_KEY] ?: false
        }

    suspend fun setConfirmDelete(confirm: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[CONFIRM_DELETE_KEY] = confirm
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] = enabled
        }
    }

    suspend fun setNotificationTime(hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATION_HOUR_KEY] = hour
            preferences[NOTIFICATION_MINUTE_KEY] = minute
        }
    }

    suspend fun setMorningReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[MORNING_ENABLED_KEY] = enabled
            preferences[MORNING_HOUR_KEY] = hour
            preferences[MORNING_MINUTE_KEY] = minute
        }
    }

    suspend fun setDayReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[DAY_ENABLED_KEY] = enabled
            preferences[DAY_HOUR_KEY] = hour
            preferences[DAY_MINUTE_KEY] = minute
        }
    }

    suspend fun setEveningReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { preferences ->
            preferences[EVENING_ENABLED_KEY] = enabled
            preferences[EVENING_HOUR_KEY] = hour
            preferences[EVENING_MINUTE_KEY] = minute
        }
    }

    suspend fun setUseSimpleLabels(useSimple: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_SIMPLE_LABELS_KEY] = useSimple
        }
    }
}
