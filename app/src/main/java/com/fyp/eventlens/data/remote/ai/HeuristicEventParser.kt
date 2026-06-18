package com.fyp.eventlens.data.remote.ai

import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventCategory
import com.fyp.eventlens.domain.model.EventPriority
import com.fyp.eventlens.domain.model.MeetingPlatform
import com.fyp.eventlens.domain.repository.EmailContent
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A dependency-free, offline fallback used when no Gemini key is configured or the
 * AI call fails. It is intentionally conservative: it only emits an event when it
 * finds both a recognizable event signal AND a parseable time, so it never floods
 * the user with false positives. The real intelligence lives in [GeminiEventDetector].
 */
@Singleton
class HeuristicEventParser @Inject constructor() {

    private val meetingLinkRegex = Regex(
        "https?://(?:[\\w-]+\\.)?(?:meet\\.google\\.com|zoom\\.us|teams\\.microsoft\\.com|teams\\.live\\.com|webex\\.com)/\\S+",
        RegexOption.IGNORE_CASE
    )

    private val timeRegex = Regex(
        "\\b((?:[01]?\\d|2[0-3])(?::[0-5]\\d)?)\\s*([ap]\\.?m\\.?)\\b",
        RegexOption.IGNORE_CASE
    )

    private val eventKeywords = listOf(
        "meeting", "invite", "invitation", "appointment", "webinar", "interview",
        "scheduled", "calendar", "rsvp", "conference", "call", "booking", "reservation",
        "flight", "itinerary", "deadline", "due", "register"
    )

    fun parse(email: EmailContent): List<Event> {
        val haystack = "${email.subject}\n${email.body}".lowercase()
        val hasSignal = eventKeywords.any { it in haystack }
        if (!hasSignal) return emptyList()

        val link = meetingLinkRegex.find(email.body)?.value
        val start = guessStart(email) ?: return emptyList()

        val category = when {
            "interview" in haystack -> EventCategory.INTERVIEW
            "webinar" in haystack -> EventCategory.WEBINAR
            "flight" in haystack || "itinerary" in haystack -> EventCategory.TRAVEL
            "appointment" in haystack -> EventCategory.APPOINTMENT
            "deadline" in haystack || "due" in haystack -> EventCategory.DEADLINE
            link != null || "meeting" in haystack || "call" in haystack -> EventCategory.MEETING
            else -> EventCategory.OTHER
        }

        return listOf(
            Event(
                title = email.subject.ifBlank { "Event from ${email.sender}" }.take(120),
                startTime = start,
                endTime = start.plusHours(1),
                meetingLink = link,
                meetingPlatform = MeetingPlatform.fromLink(link),
                organizer = email.sender,
                category = category,
                priority = EventPriority.NORMAL,
                confidence = 0.4f, // lower than AI; clearly a heuristic guess
                aiSummary = "Possible $category detected in “${email.subject}”.",
                sourceEmailId = email.gmailMessageId,
                accountEmail = email.accountEmail,
            )
        )
    }

    /** Very small relative/absolute time heuristic anchored to the received date. */
    private fun guessStart(email: EmailContent): LocalDateTime? {
        val received = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(email.receivedAtEpochMillis), ZoneId.systemDefault()
        )
        val text = "${email.subject}\n${email.body}".lowercase()

        val baseDate = when {
            "tomorrow" in text -> received.toLocalDate().plusDays(1)
            "today" in text -> received.toLocalDate()
            else -> received.toLocalDate().plusDays(1) // default to next day if a time is present
        }

        val match = timeRegex.find(email.body) ?: return null
        val rawHour = match.groupValues[1].substringBefore(":").toIntOrNull() ?: return null
        val minute = match.groupValues[1].substringAfter(":", "0").toIntOrNull() ?: 0
        val isPm = match.groupValues[2].startsWith("p", ignoreCase = true)
        val hour = when {
            isPm && rawHour < 12 -> rawHour + 12
            !isPm && rawHour == 12 -> 0
            else -> rawHour
        }
        if (hour !in 0..23 || minute !in 0..59) return null
        return baseDate.atTime(hour, minute)
    }
}
