package com.fyp.eventlens.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

enum class CalendarViewType { MONTH, WEEK, DAY }

data class CalendarUiState(
    val viewType: CalendarViewType = CalendarViewType.MONTH,
    val visibleMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val eventRepository: EventRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CalendarUiState())
    val state: StateFlow<CalendarUiState> = _state.asStateFlow()

    /** Events for the whole visible month, used for both grid dots and the agenda. */
    val monthEvents: StateFlow<List<Event>> = _state
        .flatMapLatest { s ->
            eventRepository.observeForMonth(s.visibleMonth.year, s.visibleMonth.monthValue)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setViewType(type: CalendarViewType) = _state.update { it.copy(viewType = type) }

    fun selectDate(date: LocalDate) = _state.update {
        it.copy(selectedDate = date, visibleMonth = YearMonth.from(date))
    }

    fun nextMonth() = _state.update { it.copy(visibleMonth = it.visibleMonth.plusMonths(1)) }
    fun previousMonth() = _state.update { it.copy(visibleMonth = it.visibleMonth.minusMonths(1)) }
}
