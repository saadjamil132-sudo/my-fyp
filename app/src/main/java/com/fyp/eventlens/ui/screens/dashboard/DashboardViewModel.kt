package com.fyp.eventlens.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.Reminder
import com.fyp.eventlens.domain.model.ReminderState
import com.fyp.eventlens.domain.model.ScannedEmail
import com.fyp.eventlens.domain.repository.EmailRepository
import com.fyp.eventlens.domain.repository.EventRepository
import com.fyp.eventlens.domain.repository.ReminderRepository
import com.fyp.eventlens.domain.usecase.ScanInboxUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class DashboardUiState(
    val upcoming: List<Event> = emptyList(),
    val todaysReminders: List<Reminder> = emptyList(),
    val recentScans: List<ScannedEmail> = emptyList(),
    val pendingApprovals: Int = 0,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    eventRepository: EventRepository,
    reminderRepository: ReminderRepository,
    emailRepository: EmailRepository,
    private val scanInbox: ScanInboxUseCase,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        eventRepository.observeUpcoming(limit = 10),
        reminderRepository.observeByState(ReminderState.ACTIVE),
        emailRepository.observeScannedEmails(),
        eventRepository.observeByStatus(com.fyp.eventlens.domain.model.EventStatus.DETECTED),
    ) { upcoming, reminders, scans, detected ->
        val today = LocalDate.now()
        DashboardUiState(
            upcoming = upcoming,
            todaysReminders = reminders.filter { it.triggerAt.toLocalDate() == today },
            recentScans = scans.take(5),
            pendingApprovals = detected.size,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    fun scanNow() {
        if (_scanState.value is ScanState.Scanning) return
        _scanState.update { ScanState.Scanning }
        viewModelScope.launch {
            _scanState.value = when (val result = scanInbox(days = 7)) {
                is AppResult.Success -> ScanState.Done(result.data)
                is AppResult.Error -> ScanState.Failed(result.message)
                AppResult.Loading -> ScanState.Scanning
            }
        }
    }

    fun consumeScanState() = _scanState.update { ScanState.Idle }

    sealed interface ScanState {
        data object Idle : ScanState
        data object Scanning : ScanState
        data class Done(val newEvents: Int) : ScanState
        data class Failed(val message: String) : ScanState
    }
}
