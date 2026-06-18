package com.fyp.eventlens.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fyp.eventlens.core.util.monthName
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.ui.components.EmptyState
import com.fyp.eventlens.ui.components.EventCard
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onOpenEvent: (Long) -> Unit,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val monthEvents by viewModel.monthEvents.collectAsStateWithLifecycle()

    val eventsByDay = monthEvents.groupBy { it.startTime.toLocalDate() }

    val agendaEvents = when (state.viewType) {
        CalendarViewType.DAY -> eventsByDay[state.selectedDate].orEmpty()
        CalendarViewType.WEEK -> {
            val weekStart = state.selectedDate.with(DayOfWeek.MONDAY)
            monthEvents.filter {
                val d = it.startTime.toLocalDate()
                !d.isBefore(weekStart) && d.isBefore(weekStart.plusDays(7))
            }
        }
        CalendarViewType.MONTH -> eventsByDay[state.selectedDate].orEmpty()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Calendar") }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    CalendarViewType.entries.forEachIndexed { index, type ->
                        SegmentedButton(
                            selected = state.viewType == type,
                            onClick = { viewModel.setViewType(type) },
                            shape = SegmentedButtonDefaults.itemShape(index, CalendarViewType.entries.size),
                        ) { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }) }
                    }
                }
            }

            if (state.viewType == CalendarViewType.MONTH) {
                item {
                    MonthHeader(
                        title = "${state.visibleMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${state.visibleMonth.year}",
                        onPrev = viewModel::previousMonth,
                        onNext = viewModel::nextMonth,
                    )
                }
                item {
                    MonthGrid(
                        month = state.visibleMonth,
                        selectedDate = state.selectedDate,
                        eventDays = eventsByDay.keys,
                        onSelect = viewModel::selectDate,
                    )
                }
            }

            item {
                Text(
                    when (state.viewType) {
                        CalendarViewType.DAY -> "Agenda · ${state.selectedDate.dayOfMonth} ${state.selectedDate.monthName()}"
                        CalendarViewType.WEEK -> "This week"
                        CalendarViewType.MONTH -> "Events on ${state.selectedDate.dayOfMonth} ${state.selectedDate.monthName()}"
                    },
                    style = MaterialTheme.typography.titleLarge,
                )
            }

            if (agendaEvents.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.EventBusy,
                        title = "No events",
                        subtitle = "Nothing scheduled for this selection.",
                    )
                }
            } else {
                items(agendaEvents, key = { it.id }) { event ->
                    EventCard(event = event, onClick = { onOpenEvent(event.id) })
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(title: String, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onPrev) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous month") }
        Text(title, style = MaterialTheme.typography.titleMedium)
        IconButton(onNext) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next month") }
    }
}

@Composable
private fun MonthGrid(
    month: java.time.YearMonth,
    selectedDate: LocalDate,
    eventDays: Set<LocalDate>,
    onSelect: (LocalDate) -> Unit,
) {
    val firstOfMonth = month.atDay(1)
    val leadingBlanks = (firstOfMonth.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
    val daysInMonth = month.lengthOfMonth()
    val cells = (0 until leadingBlanks).map { null } +
        (1..daysInMonth).map { month.atDay(it) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth()) {
            DayOfWeek.entries.forEach { dow ->
                Text(
                    dow.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    DayCell(
                        date = date,
                        isSelected = date == selectedDate,
                        hasEvent = date != null && date in eventDays,
                        onClick = { date?.let(onSelect) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate?,
    isSelected: Boolean,
    hasEvent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.aspectRatio(1f).padding(2.dp).clickable(enabled = date != null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (date == null) return@Box
        val isToday = date == LocalDate.now()
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            isToday -> MaterialTheme.colorScheme.primaryContainer
                            else -> Color.Transparent
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                )
            }
            Box(
                Modifier.size(5.dp).clip(CircleShape).background(
                    if (hasEvent) MaterialTheme.colorScheme.tertiary else Color.Transparent
                )
            )
        }
    }
}
