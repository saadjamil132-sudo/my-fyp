package com.fyp.eventlens.ui.screens.eventdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.Reminder
import com.fyp.eventlens.domain.repository.CalendarRepository
import com.fyp.eventlens.domain.repository.EventRepository
import com.fyp.eventlens.domain.repository.ReminderRepository
import com.fyp.eventlens.domain.usecase.ApproveEventUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventDetailUiState(
    val event: Event? = null,
    val reminders: List<Reminder> = emptyList(),
    val message: String? = null,
    val isLoading: Boolean = true,
)

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val eventRepository: EventRepository,
    private val reminderRepository: ReminderRepository,
    private val calendarRepository: CalendarRepository,
    private val approveEvent: ApproveEventUseCase,
) : ViewModel() {

    private val eventId: Long = savedStateHandle.get<Long>("eventId") ?: -1L

    private val _state = MutableStateFlow(EventDetailUiState())
    val state: StateFlow<EventDetailUiState> = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            reminderRepository.observeForEvent(eventId).collect { reminders ->
                _state.update { it.copy(reminders = reminders) }
            }
        }
    }

    private fun load() = viewModelScope.launch {
        val event = eventRepository.getById(eventId)
        _state.update { it.copy(event = event, isLoading = false) }
    }

    fun approve() = viewModelScope.launch {
        val event = _state.value.event ?: return@launch
        when (val r = approveEvent(event)) {
            is AppResult.Error -> setMessage(r.message)
            else -> {
                setMessage("Approved and reminder created")
                load()
            }
        }
    }

    fun syncToGoogle() = viewModelScope.launch {
        val event = _state.value.event ?: return@launch
        setMessage(
            when (val r = calendarRepository.syncToGoogle(event)) {
                is AppResult.Success -> "Synced to Google Calendar"
                is AppResult.Error -> r.message
                AppResult.Loading -> "Syncing…"
            }
        )
        load()
    }

    fun syncToDevice() = viewModelScope.launch {
        val event = _state.value.event ?: return@launch
        setMessage(
            when (val r = calendarRepository.syncToDevice(event)) {
                is AppResult.Success -> "Added to device calendar"
                is AppResult.Error -> r.message
                AppResult.Loading -> "Syncing…"
            }
        )
        load()
    }

    fun delete(onDeleted: () -> Unit) = viewModelScope.launch {
        eventRepository.delete(eventId)
        onDeleted()
    }

    private fun setMessage(msg: String) = _state.update { it.copy(message = msg) }
    fun consumeMessage() = _state.update { it.copy(message = null) }
}
