package com.fyp.eventlens.domain.model

import java.time.LocalDateTime

/** How long before the event the user wants to be reminded. */
enum class ReminderOffset(val minutesBefore: Long, val label: String) {
    AT_TIME(0, "At time of event"),
    FIVE_MIN(5, "5 minutes before"),
    FIFTEEN_MIN(15, "15 minutes before"),
    THIRTY_MIN(30, "30 minutes before"),
    ONE_HOUR(60, "1 hour before"),
    ONE_DAY(60 * 24, "1 day before");

    companion object {
        fun fromMinutes(minutes: Long): ReminderOffset =
            entries.firstOrNull { it.minutesBefore == minutes } ?: FIFTEEN_MIN
    }
}

enum class ReminderRecurrence(val label: String) {
    NONE("Does not repeat"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

enum class ReminderState {
    ACTIVE,
    SNOOZED,
    COMPLETED,
    DISMISSED
}

/**
 * A reminder/alarm attached to an [Event]. The [triggerAt] timestamp is what the
 * AlarmManager is scheduled against; it is derived from the event start minus the
 * chosen [offset], but stored explicitly so snoozing can move it independently.
 */
data class Reminder(
    val id: Long = 0,
    val eventId: Long,
    val triggerAt: LocalDateTime,
    val offset: ReminderOffset = ReminderOffset.FIFTEEN_MIN,
    val recurrence: ReminderRecurrence = ReminderRecurrence.NONE,
    val priority: EventPriority = EventPriority.NORMAL,
    /** Resource/URI of the alarm sound, or null for the default. */
    val soundUri: String? = null,
    val vibrate: Boolean = true,
    val state: ReminderState = ReminderState.ACTIVE,
    val snoozedUntil: LocalDateTime? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
)
