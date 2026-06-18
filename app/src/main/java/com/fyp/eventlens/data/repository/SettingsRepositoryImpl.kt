package com.fyp.eventlens.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.fyp.eventlens.domain.model.ReminderOffset
import com.fyp.eventlens.domain.repository.AppSettings
import com.fyp.eventlens.domain.repository.SettingsRepository
import com.fyp.eventlens.domain.repository.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val REMINDER_OFFSET = longPreferencesKey("default_reminder_offset")
        val AUTO_SYNC_GOOGLE = booleanPreferencesKey("auto_sync_google")
        val AUTO_SYNC_DEVICE = booleanPreferencesKey("auto_sync_device")
        val AUTO_APPROVE = booleanPreferencesKey("auto_approve_high_confidence")
        val BG_SCAN = booleanPreferencesKey("background_scan")
        val SCAN_INTERVAL = intPreferencesKey("scan_interval_hours")
        val AI_SUMMARIES = booleanPreferencesKey("ai_summaries")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val ALARM_SOUND = stringPreferencesKey("default_alarm_sound")
    }

    override val settings: Flow<AppSettings> = dataStore.data.map { p ->
        AppSettings(
            themeMode = p[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            dynamicColor = p[Keys.DYNAMIC_COLOR] ?: true,
            defaultReminderOffset = ReminderOffset.fromMinutes(p[Keys.REMINDER_OFFSET] ?: 15L),
            autoSyncToGoogleCalendar = p[Keys.AUTO_SYNC_GOOGLE] ?: true,
            autoSyncToDeviceCalendar = p[Keys.AUTO_SYNC_DEVICE] ?: false,
            autoApproveHighConfidence = p[Keys.AUTO_APPROVE] ?: false,
            backgroundScanEnabled = p[Keys.BG_SCAN] ?: true,
            scanIntervalHours = p[Keys.SCAN_INTERVAL] ?: 6,
            aiSummariesEnabled = p[Keys.AI_SUMMARIES] ?: true,
            notificationsEnabled = p[Keys.NOTIFICATIONS] ?: true,
            defaultAlarmSoundUri = p[Keys.ALARM_SOUND],
        )
    }

    override suspend fun setThemeMode(mode: ThemeMode) =
        edit { it[Keys.THEME] = mode.name }

    override suspend fun setDynamicColor(enabled: Boolean) =
        edit { it[Keys.DYNAMIC_COLOR] = enabled }

    override suspend fun setDefaultReminderOffset(offset: ReminderOffset) =
        edit { it[Keys.REMINDER_OFFSET] = offset.minutesBefore }

    override suspend fun setAutoSyncToGoogle(enabled: Boolean) =
        edit { it[Keys.AUTO_SYNC_GOOGLE] = enabled }

    override suspend fun setAutoSyncToDevice(enabled: Boolean) =
        edit { it[Keys.AUTO_SYNC_DEVICE] = enabled }

    override suspend fun setAutoApproveHighConfidence(enabled: Boolean) =
        edit { it[Keys.AUTO_APPROVE] = enabled }

    override suspend fun setBackgroundScanEnabled(enabled: Boolean) =
        edit { it[Keys.BG_SCAN] = enabled }

    override suspend fun setScanIntervalHours(hours: Int) =
        edit { it[Keys.SCAN_INTERVAL] = hours }

    override suspend fun setAiSummariesEnabled(enabled: Boolean) =
        edit { it[Keys.AI_SUMMARIES] = enabled }

    override suspend fun setNotificationsEnabled(enabled: Boolean) =
        edit { it[Keys.NOTIFICATIONS] = enabled }

    override suspend fun setDefaultAlarmSound(uri: String?) =
        edit { prefs -> if (uri == null) prefs.remove(Keys.ALARM_SOUND) else prefs[Keys.ALARM_SOUND] = uri }

    private suspend inline fun edit(crossinline block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        dataStore.edit { block(it) }
    }
}
