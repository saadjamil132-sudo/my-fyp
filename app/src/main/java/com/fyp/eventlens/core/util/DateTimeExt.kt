package com.fyp.eventlens.core.util

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
private val dayMonthFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())
private val fullFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy 'at' h:mm a", Locale.getDefault())

fun LocalDateTime.formatTime(): String = format(timeFormatter)
fun LocalDateTime.formatDayMonth(): String = format(dayMonthFormatter)
fun LocalDateTime.formatFull(): String = format(fullFormatter)

/** Human-friendly relative label like "in 2h", "Tomorrow", "3 days ago". */
fun LocalDateTime.relativeLabel(now: LocalDateTime = LocalDateTime.now()): String {
    val duration = Duration.between(now, this)
    val minutes = duration.toMinutes()
    return when {
        minutes in 0..0 -> "Now"
        minutes in 1..59 -> "in ${minutes}m"
        minutes in 60..1439 -> "in ${duration.toHours()}h"
        toLocalDate() == now.toLocalDate().plusDays(1) -> "Tomorrow"
        toLocalDate() == now.toLocalDate() -> "Today"
        minutes < 0 && minutes > -60 -> "${-minutes}m ago"
        minutes <= -60 && minutes > -1440 -> "${-duration.toHours()}h ago"
        else -> formatDayMonth()
    }
}

fun LocalDate.monthName(): String =
    month.getDisplayName(TextStyle.FULL, Locale.getDefault())
