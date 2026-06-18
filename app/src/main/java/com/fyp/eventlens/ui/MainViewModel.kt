package com.fyp.eventlens.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.domain.repository.AuthRepository
import com.fyp.eventlens.domain.repository.SettingsRepository
import com.fyp.eventlens.domain.repository.ThemeMode
import com.fyp.eventlens.work.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MainUiState(
    val isLoading: Boolean = true,
    val isSignedIn: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
)

@HiltViewModel
class MainViewModel @Inject constructor(
    authRepository: AuthRepository,
    settingsRepository: SettingsRepository,
    private val syncScheduler: SyncScheduler,
) : ViewModel() {

    val uiState: StateFlow<MainUiState> =
        combine(authRepository.isSignedIn, settingsRepository.settings) { signedIn, settings ->
            MainUiState(
                isLoading = false,
                isSignedIn = signedIn,
                themeMode = settings.themeMode,
                dynamicColor = settings.dynamicColor,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(),
        )

    init {
        // Keep the background scan in sync with the user's preference.
        settingsRepository.settings.onEach { settings ->
            if (settings.backgroundScanEnabled) {
                syncScheduler.schedulePeriodicScan(settings.scanIntervalHours)
            } else {
                syncScheduler.cancel()
            }
        }.launchIn(viewModelScope)
    }
}
