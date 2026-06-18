package com.fyp.eventlens.ui.screens.emailscan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventStatus
import com.fyp.eventlens.domain.model.ScannedEmail
import com.fyp.eventlens.domain.repository.EmailRepository
import com.fyp.eventlens.domain.repository.EventRepository
import com.fyp.eventlens.domain.usecase.ApproveEventUseCase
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
import javax.inject.Inject

data class EmailScanUiState(
    val scannedEmails: List<ScannedEmail> = emptyList(),
    val detectedEvents: List<Event> = emptyList(),
    val isScanning: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class EmailScanViewModel @Inject constructor(
    emailRepository: EmailRepository,
    eventRepository: EventRepository,
    private val scanInbox: ScanInboxUseCase,
    private val approveEvent: ApproveEventUseCase,
    private val eventRepo: EventRepository,
) : ViewModel() {

    private val isScanning = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<EmailScanUiState> = combine(
        emailRepository.observeScannedEmails(),
        eventRepository.observeByStatus(EventStatus.DETECTED),
        isScanning,
        message,
    ) { emails, detected, scanning, msg ->
        EmailScanUiState(
            scannedEmails = emails,
            detectedEvents = detected,
            isScanning = scanning,
            message = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EmailScanUiState())

    fun scanNow() {
        if (isScanning.value) return
        isScanning.value = true
        viewModelScope.launch {
            message.value = when (val result = scanInbox(days = 7)) {
                is AppResult.Success ->
                    if (result.data > 0) "Detected ${result.data} new event(s)" else "No new events found"
                is AppResult.Error -> result.message
                AppResult.Loading -> null
            }
            isScanning.value = false
        }
    }

    fun approve(event: Event) = viewModelScope.launch {
        when (val r = approveEvent(event)) {
            is AppResult.Error -> message.value = r.message
            else -> message.value = "Added “${event.title}” to your calendar"
        }
    }

    fun dismiss(event: Event) = viewModelScope.launch {
        eventRepo.updateStatus(event.id, EventStatus.DISMISSED)
    }

    fun consumeMessage() = message.update { null }
}
