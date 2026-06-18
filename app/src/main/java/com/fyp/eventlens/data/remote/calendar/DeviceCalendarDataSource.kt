package com.fyp.eventlens.data.remote.calendar

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.provider.CalendarContract
import com.fyp.eventlens.domain.model.Event
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneId
import java.util.TimeZone
import javax.inject.Inject

/**
 * Writes events to the on-device calendar via [CalendarContract].
 * Requires READ_CALENDAR / WRITE_CALENDAR runtime permissions.
 */
class DeviceCalendarDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun insertEvent(event: Event): Long = withContext(Dispatchers.IO) {
        val calendarId = primaryCalendarId() ?: error("No writable device calendar found")
        val zone = ZoneId.systemDefault()
        val start = event.startTime.atZone(zone).toInstant().toEpochMilli()
        val end = (event.endTime ?: event.startTime.plusHours(1))
            .atZone(zone).toInstant().toEpochMilli()

        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.TITLE, event.title)
            put(CalendarContract.Events.DESCRIPTION, event.aiSummary ?: event.notes)
            put(CalendarContract.Events.EVENT_LOCATION, event.location ?: event.meetingLink)
            put(CalendarContract.Events.DTSTART, start)
            put(CalendarContract.Events.DTEND, end)
            put(CalendarContract.Events.ALL_DAY, if (event.isAllDay) 1 else 0)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        }

        val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
            ?: error("Failed to insert into device calendar")
        ContentUris.parseId(uri)
    }

    private fun primaryCalendarId(): Long? {
        val projection = arrayOf(CalendarContract.Calendars._ID)
        val selection =
            "${CalendarContract.Calendars.VISIBLE} = 1 AND " +
                "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ${CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR}"
        context.contentResolver.query(
            CalendarContract.Calendars.CONTENT_URI, projection, selection, null,
            "${CalendarContract.Calendars.IS_PRIMARY} DESC"
        )?.use { cursor ->
            if (cursor.moveToFirst()) return cursor.getLong(0)
        }
        return null
    }
}
