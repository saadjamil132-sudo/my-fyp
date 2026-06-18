package com.fyp.eventlens.domain.model

import java.time.LocalDateTime

/** Outcome of running the AI detector over a single email. */
enum class DetectionStatus {
    PENDING,        // queued for analysis
    ANALYZING,      // currently being processed by the AI layer
    EVENT_FOUND,    // one or more events extracted
    NO_EVENT,       // analyzed, nothing actionable
    FAILED          // analysis errored (network/quota/parse)
}

/**
 * Represents a Gmail message that was pulled in during a scan, along with the
 * result of analysing it. Stored locally so the Email Scan screen works offline
 * and we never re-process the same message twice.
 */
data class ScannedEmail(
    val id: Long = 0,
    val gmailMessageId: String,
    val threadId: String? = null,
    val accountEmail: String,
    val sender: String,
    val subject: String,
    val snippet: String,
    val receivedAt: LocalDateTime,
    val status: DetectionStatus = DetectionStatus.PENDING,
    /** Number of events extracted from this email. */
    val detectedEventCount: Int = 0,
    val errorMessage: String? = null,
    val scannedAt: LocalDateTime = LocalDateTime.now(),
)
