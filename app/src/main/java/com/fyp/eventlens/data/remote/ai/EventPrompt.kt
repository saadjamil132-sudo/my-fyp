package com.fyp.eventlens.data.remote.ai

import com.fyp.eventlens.domain.repository.EmailContent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Builds the system + user prompt for event extraction. */
object EventPrompt {

    private val isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX")

    fun build(email: EmailContent): String {
        val receivedAt = Instant.ofEpochMilli(email.receivedAtEpochMillis)
            .atZone(ZoneId.systemDefault())
        val nowContext = receivedAt.format(isoFormatter)

        // Trim very long bodies to stay within token limits while keeping the
        // meaningful header content where event details usually live.
        val body = email.body.take(6000)

        return """
You are an assistant that extracts calendar events from emails. Read the email
below and return ONLY valid JSON matching this schema:

{
  "events": [
    {
      "title": string,
      "start_iso": string (ISO-8601 with timezone offset, e.g. 2025-06-20T14:00:00+05:00),
      "end_iso": string | null,
      "all_day": boolean,
      "location": string | null,
      "meeting_link": string | null,
      "organizer": string | null,
      "category": one of ["MEETING","APPOINTMENT","WEBINAR","TRAVEL","INTERVIEW","DEADLINE","SOCIAL","OTHER"],
      "priority": one of ["LOW","NORMAL","HIGH","URGENT"],
      "summary": string (one concise sentence),
      "notes": string | null,
      "confidence": number between 0 and 1
    }
  ]
}

Rules:
- The email was received at $nowContext. Resolve relative dates ("tomorrow",
  "next Tuesday", "in 2 hours") against that timestamp and the sender's timezone.
- Detect meeting invitations, appointments, webinars, travel bookings, interviews,
  deadlines, and date-related notifications.
- Extract Google Meet / Zoom / Teams / Webex links into meeting_link.
- If the email contains no real event, return {"events": []}.
- Do not invent details. Use null when unknown. Output JSON only, no prose.

EMAIL
From: ${email.sender}
Subject: ${email.subject}
Body:
$body
""".trimIndent()
    }
}
