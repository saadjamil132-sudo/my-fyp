package com.fyp.eventlens.domain.repository

import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event

/** Plain content of an email handed to the AI layer for analysis. */
data class EmailContent(
    val gmailMessageId: String,
    val accountEmail: String,
    val sender: String,
    val subject: String,
    val body: String,
    val receivedAtEpochMillis: Long,
)

/**
 * The AI Assistant layer. Implementations use an LLM (Gemini by default) to read
 * natural-language email content and extract structured events, including
 * relative dates ("next Tuesday"), meeting links, and a concise summary.
 */
interface EventDetector {
    suspend fun detectEvents(email: EmailContent): AppResult<List<Event>>

    /** Suggests a sensible reminder offset (minutes before) given an event. */
    suspend fun suggestReminderMinutes(event: Event): AppResult<Long>
}
