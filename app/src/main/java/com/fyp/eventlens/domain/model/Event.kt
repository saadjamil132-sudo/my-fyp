package com.fyp.eventlens.domain.model

import java.time.LocalDateTime

/**
 * A calendar event that was either detected from an email or created manually.
 *
 * This is the central domain entity of the app. It is intentionally decoupled
 * from any persistence or network representation; mappers translate to/from the
 * Room entity and the AI/Gmail/Calendar DTOs.
 */
data class Event(
    val id: Long = 0,
    val title: String,
    val description: String? = null,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime? = null,
    val isAllDay: Boolean = false,
    val location: String? = null,
    val meetingLink: String? = null,
    val meetingPlatform: MeetingPlatform = MeetingPlatform.NONE,
    val organizer: String? = null,
    val notes: String? = null,
    val category: EventCategory = EventCategory.OTHER,
    val priority: EventPriority = EventPriority.NORMAL,
    val status: EventStatus = EventStatus.DETECTED,
    /** AI confidence that this email actually describes a real event (0f..1f). */
    val confidence: Float = 1f,
    /** Short AI-generated summary suitable for cards and notifications. */
    val aiSummary: String? = null,
    /** Gmail message id this event was extracted from, if any. */
    val sourceEmailId: String? = null,
    /** Account (email address) this event belongs to — supports multi-account. */
    val accountEmail: String? = null,
    /** Id of the event in Google Calendar once synced, used to avoid duplicates. */
    val googleCalendarEventId: String? = null,
    /** Id of the event in the device's local calendar provider once synced. */
    val deviceCalendarEventId: Long? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
) {
    val isSyncedToGoogle: Boolean get() = googleCalendarEventId != null
    val isSyncedToDevice: Boolean get() = deviceCalendarEventId != null

    /** A stable fingerprint used to detect duplicate events across sources. */
    val dedupeKey: String
        get() = "${title.trim().lowercase()}|${startTime.toLocalDate()}|${startTime.hour}:${startTime.minute}"
}
