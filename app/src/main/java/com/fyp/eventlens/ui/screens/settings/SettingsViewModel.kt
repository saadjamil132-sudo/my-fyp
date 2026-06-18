package com.fyp.eventlens.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.domain.model.ReminderOffset
import com.fyp.eventlens.domain.repository.AppSettings
import com.fyp.eventlens.domain.repository.SettingsRepository
import com.fyp.eventlens.domain.repository.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setThemeMode(mode: ThemeMode) = launch { settingsRepository.setThemeMode(mode) }
    fun setDynamicColor(enabled: Boolean) = launch { settingsRepository.setDynamicColor(enabled) }
    fun setReminderOffset(offset: ReminderOffset) = launch { settingsRepository.setDefaultReminderOffset(offset) }
    fun setAutoSyncGoogle(enabled: Boolean) = launch { settingsRepository.setAutoSyncToGoogle(enabled) }
    fun setAutoSyncDevice(enabled: Boolean) = launch { settingsRepository.setAutoSyncToDevice(enabled) }
    fun setAutoApprove(enabled: Boolean) = launch { settingsRepository.setAutoApproveHighConfidence(enabled) }
    fun setBackgroundScan(enabled: Boolean) = launch { settingsRepository.setBackgroundScanEnabled(enabled) }
    fun setScanInterval(hours: Int) = launch { settingsRepository.setScanIntervalHours(hours) }
    fun setAiSummaries(enabled: Boolean) = launch { settingsRepository.setAiSummariesEnabled(enabled) }
    fun setNotifications(enabled: Boolean) = launch { settingsRepository.setNotificationsEnabled(enabled) }

    private fun launch(block: suspend () -> Unit) = viewModelScope.launch { block() }
}
