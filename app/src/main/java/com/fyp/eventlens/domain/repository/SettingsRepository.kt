package com.fyp.eventlens.domain.repository

import com.fyp.eventlens.domain.model.ReminderOffset
import kotlinx.coroutines.flow.Flow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** User-configurable preferences, persisted in DataStore. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val defaultReminderOffset: ReminderOffset = ReminderOffset.FIFTEEN_MIN,
    val autoSyncToGoogleCalendar: Boolean = true,
    val autoSyncToDeviceCalendar: Boolean = false,
    val autoApproveHighConfidence: Boolean = false,
    val backgroundScanEnabled: Boolean = true,
    val scanIntervalHours: Int = 6,
    val aiSummariesEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val defaultAlarmSoundUri: String? = null,
)

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setDefaultReminderOffset(offset: ReminderOffset)
    suspend fun setAutoSyncToGoogle(enabled: Boolean)
    suspend fun setAutoSyncToDevice(enabled: Boolean)
    suspend fun setAutoApproveHighConfidence(enabled: Boolean)
    suspend fun setBackgroundScanEnabled(enabled: Boolean)
    suspend fun setScanIntervalHours(hours: Int)
    suspend fun setAiSummariesEnabled(enabled: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setDefaultAlarmSound(uri: String?)
}
