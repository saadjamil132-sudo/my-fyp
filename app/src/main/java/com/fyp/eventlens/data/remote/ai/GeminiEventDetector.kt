package com.fyp.eventlens.data.remote.ai

import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventCategory
import com.fyp.eventlens.domain.model.EventPriority
import com.fyp.eventlens.domain.model.MeetingPlatform
import com.fyp.eventlens.domain.repository.EmailContent
import com.fyp.eventlens.domain.repository.EventDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Primary implementation of the AI Assistant layer. Uses Gemini to extract events
 * from natural-language email text and degrades gracefully to [HeuristicEventParser]
 * when the API key is absent or a call fails — so the app is always usable.
 */
@Singleton
class GeminiEventDetector @Inject constructor(
    private val api: GeminiApi,
    private val heuristic: HeuristicEventParser,
    private val json: Json,
    @Named("geminiApiKey") private val apiKey: String,
) : EventDetector {

    private val hasKey: Boolean get() = apiKey.isNotBlank()

    override suspend fun detectEvents(email: EmailContent): AppResult<List<Event>> =
        withContext(Dispatchers.IO) {
            if (!hasKey) {
                return@withContext AppResult.Success(heuristic.parse(email))
            }
            try {
                val request = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(EventPrompt.build(email)))))
                )
                val response = api.generateContent(apiKey, request)
                val raw = response.candidates.firstOrNull()
                    ?.content?.parts?.firstOrNull()?.text
                    ?: return@withContext AppResult.Success(heuristic.parse(email))

                val payload = json.decodeFromString<DetectedEventsPayload>(sanitize(raw))
                AppResult.Success(payload.events.mapNotNull { it.toDomain(email) })
            } catch (e: Exception) {
                // Fall back rather than failing the whole scan on a single bad email.
                AppResult.Success(heuristic.parse(email))
            }
        }

    override suspend fun suggestReminderMinutes(event: Event): AppResult<Long> {
        // Importance-aware default: more lead time for high-stakes events.
        val minutes = when (event.priority) {
            EventPriority.URGENT -> 60L * 24
            EventPriority.HIGH -> 60L
            EventPriority.NORMAL -> 30L
            EventPriority.LOW -> 15L
        }
        return AppResult.Success(minutes)
    }

    /** Models occasionally wrap JSON in ```json fences; strip them defensively. */
    private fun sanitize(raw: String): String = raw
        .trim()
        .removePrefix("```json")
        .removePrefix("```")
        .removeSuffix("```")
        .trim()

    private fun DetectedEventDto.toDomain(email: EmailContent): Event? {
        val start = parseIso(startIso) ?: return null
        val link = meetingLink
        return Event(
            title = title.trim().ifBlank { return null },
            startTime = start,
            endTime = parseIso(endIso) ?: if (!allDay) start.plusHours(1) else null,
            isAllDay = allDay,
            location = location,
            meetingLink = link,
            meetingPlatform = MeetingPlatform.fromLink(link),
            organizer = organizer ?: email.sender,
            notes = notes,
            category = EventCategory.fromString(category),
            priority = EventPriority.fromString(priority),
            confidence = confidence.coerceIn(0f, 1f),
            aiSummary = summary,
            sourceEmailId = email.gmailMessageId,
            accountEmail = email.accountEmail,
        )
    }

    private fun parseIso(value: String?): java.time.LocalDateTime? {
        if (value.isNullOrBlank()) return null
        return runCatching {
            OffsetDateTime.parse(value).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
        }.recoverCatching {
            java.time.LocalDateTime.parse(value)
        }.getOrNull()
    }

    @Suppress("unused")
    private fun durationLabel(d: Duration) = d.toMinutes()
}
