package com.fyp.eventlens.domain.repository

import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event

interface CalendarRepository {
    /** Pushes an approved event to Google Calendar, returning the remote event id. */
    suspend fun syncToGoogle(event: Event): AppResult<String>

    /** Writes an event to the device's local calendar provider. */
    suspend fun syncToDevice(event: Event): AppResult<Long>

    /** Syncs every approved-but-unsynced event to the user's chosen targets. */
    suspend fun syncAllPending(): AppResult<Int>
}
