package com.fyp.eventlens.ui.screens.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.Reminder
import com.fyp.eventlens.domain.model.ReminderState
import com.fyp.eventlens.domain.repository.EventRepository
import com.fyp.eventlens.domain.repository.ReminderRepository
import com.fyp.eventlens.domain.usecase.SnoozeReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** A reminder joined with the event it belongs to, for display. */
data class ReminderListItem(val reminder: Reminder, val event: Event?)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RemindersViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val eventRepository: EventRepository,
    private val snoozeReminder: SnoozeReminderUseCase,
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(ReminderState.ACTIVE)
    val selectedTab: StateFlow<ReminderState> = _selectedTab.asStateFlow()

    val items: StateFlow<List<ReminderListItem>> = _selectedTab
        .flatMapLatest { state ->
            reminderRepository.observeByState(state).map { reminders ->
                // map's transform is suspending, so we can hydrate the linked event.
                reminders.map { r -> ReminderListItem(r, eventRepository.getById(r.eventId)) }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectTab(state: ReminderState) = _selectedTab.update { state }

    fun snooze(id: Long, minutes: Long) = viewModelScope.launch { snoozeReminder(id, minutes) }
    fun complete(id: Long) = viewModelScope.launch { reminderRepository.complete(id) }
    fun dismiss(id: Long) = viewModelScope.launch { reminderRepository.dismiss(id) }
    fun delete(id: Long) = viewModelScope.launch { reminderRepository.delete(id) }
}
