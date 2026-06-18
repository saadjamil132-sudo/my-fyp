package com.fyp.eventlens.data.remote.calendar

import android.content.Context
import com.fyp.eventlens.core.util.Constants
import com.fyp.eventlens.data.remote.gmail.GoogleHttpProvider
import com.fyp.eventlens.domain.model.Event
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.util.DateTime
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.model.EventAttendee
import com.google.api.services.calendar.model.EventDateTime
import com.google.api.services.calendar.model.EventReminder
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneId
import com.google.api.services.calendar.model.Event as GEvent

/** Writes events to the user's primary Google Calendar. */
class GoogleCalendarDataSource @javax.inject.Inject constructor(
    @ApplicationContext private val context: Context,
    private val httpProvider: GoogleHttpProvider,
) {
    suspend fun insertEvent(accountEmail: String, event: Event): String =
        withContext(Dispatchers.IO) {
            val service = calendarFor(accountEmail)
            val gEvent = event.toGoogleEvent()
            val created = service.events().insert("primary", gEvent).execute()
            created.id
        }

    private fun calendarFor(accountEmail: String): Calendar {
        val credential = GoogleAccountCredential
            .usingOAuth2(context, listOf(Constants.SCOPE_CALENDAR))
            .apply { selectedAccountName = accountEmail }
        return Calendar.Builder(
            httpProvider.transport,
            httpProvider.jsonFactory,
            credential
        ).setApplicationName("EventLens").build()
    }

    private fun Event.toGoogleEvent(): GEvent {
        val zone = ZoneId.systemDefault()
        val startMillis = startTime.atZone(zone).toInstant().toEpochMilli()
        val endMillis = (endTime ?: startTime.plusHours(1)).atZone(zone).toInstant().toEpochMilli()

        return GEvent().apply {
            summary = title
            location = this@toGoogleEvent.location
            description = buildString {
                aiSummary?.let { appendLine(it).appendLine() }
                meetingLink?.let { appendLine("Join: $it") }
                notes?.let { appendLine(it) }
            }.trim().ifBlank { null }

            start = EventDateTime().setDateTime(DateTime(startMillis)).setTimeZone(zone.id)
            end = EventDateTime().setDateTime(DateTime(endMillis)).setTimeZone(zone.id)

            this@toGoogleEvent.organizer?.let { org ->
                attendees = listOf(EventAttendee().setEmail(extractEmail(org)).setOrganizer(true))
            }
            reminders = GEvent.Reminders().apply {
                useDefault = false
                overrides = listOf(
                    EventReminder().setMethod("popup").setMinutes(30)
                )
            }
        }
    }

    private fun extractEmail(value: String): String =
        Regex("[\\w.+-]+@[\\w.-]+").find(value)?.value ?: value
}
