package com.fyp.eventlens.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class EventTest {

    private fun sample(title: String, start: LocalDateTime) = Event(title = title, startTime = start)

    @Test
    fun `dedupeKey is stable for same title and time regardless of case`() {
        val start = LocalDateTime.of(2025, 6, 20, 14, 0)
        val a = sample("Team Sync", start)
        val b = sample("team sync", start)
        assertEquals(a.dedupeKey, b.dedupeKey)
    }

    @Test
    fun `dedupeKey differs when time changes`() {
        val a = sample("Demo", LocalDateTime.of(2025, 6, 20, 14, 0))
        val b = sample("Demo", LocalDateTime.of(2025, 6, 20, 15, 0))
        assertFalse(a.dedupeKey == b.dedupeKey)
    }

    @Test
    fun `sync flags reflect ids`() {
        val event = sample("Demo", LocalDateTime.now())
        assertFalse(event.isSyncedToGoogle)
        assertTrue(event.copy(googleCalendarEventId = "g123").isSyncedToGoogle)
        assertTrue(event.copy(deviceCalendarEventId = 5L).isSyncedToDevice)
    }

    @Test
    fun `meeting platform inferred from link`() {
        assertEquals(MeetingPlatform.ZOOM, MeetingPlatform.fromLink("https://us02web.zoom.us/j/123"))
        assertEquals(MeetingPlatform.GOOGLE_MEET, MeetingPlatform.fromLink("https://meet.google.com/abc"))
        assertEquals(MeetingPlatform.NONE, MeetingPlatform.fromLink(null))
    }
}
