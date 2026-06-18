package com.fyp.eventlens.data.remote.ai

import com.fyp.eventlens.domain.model.EventCategory
import com.fyp.eventlens.domain.model.MeetingPlatform
import com.fyp.eventlens.domain.repository.EmailContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class HeuristicEventParserTest {

    private lateinit var parser: HeuristicEventParser

    private val baseReceived = LocalDate.of(2025, 6, 16)
        .atTime(9, 0)
        .atZone(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    @Before
    fun setUp() {
        parser = HeuristicEventParser()
    }

    private fun email(subject: String, body: String) = EmailContent(
        gmailMessageId = "m1",
        accountEmail = "user@example.com",
        sender = "Alice <alice@example.com>",
        subject = subject,
        body = body,
        receivedAtEpochMillis = baseReceived,
    )

    @Test
    fun `returns empty when no event keywords present`() {
        val result = parser.parse(email("Hello", "Just saying hi, no plans here."))
        assertTrue(result.isEmpty())
    }

    @Test
    fun `extracts a meeting with a google meet link`() {
        val result = parser.parse(
            email(
                "Project sync meeting",
                "Let's meet tomorrow at 3pm. Join: https://meet.google.com/abc-defg-hij"
            )
        )
        assertEquals(1, result.size)
        val event = result.first()
        assertEquals(EventCategory.MEETING, event.category)
        assertEquals(MeetingPlatform.GOOGLE_MEET, event.meetingPlatform)
        assertNotNull(event.meetingLink)
        // tomorrow relative to 2025-06-16 is 2025-06-17 at 15:00
        assertEquals(LocalDate.of(2025, 6, 17), event.startTime.toLocalDate())
        assertEquals(15, event.startTime.hour)
    }

    @Test
    fun `classifies interview emails`() {
        val result = parser.parse(
            email("Interview invitation", "Your interview is scheduled today at 11am.")
        )
        assertEquals(1, result.size)
        assertEquals(EventCategory.INTERVIEW, result.first().category)
        assertEquals(LocalDate.of(2025, 6, 16), result.first().startTime.toLocalDate())
    }

    @Test
    fun `requires a parseable time even with keywords`() {
        val result = parser.parse(
            email("Meeting soon", "We should have a meeting at some point.")
        )
        assertTrue(result.isEmpty())
    }
}
