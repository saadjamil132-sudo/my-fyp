package com.fyp.eventlens.domain.repository

import com.fyp.eventlens.domain.model.Reminder
import com.fyp.eventlens.domain.model.ReminderState
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {
    fun observeByState(state: ReminderState): Flow<List<Reminder>>
    fun observeForEvent(eventId: Long): Flow<List<Reminder>>

    suspend fun getById(id: Long): Reminder?
    suspend fun getAllActive(): List<Reminder>

    /** Persists the reminder and schedules the underlying system alarm. */
    suspend fun schedule(reminder: Reminder): Long
    suspend fun snooze(id: Long, minutes: Long)
    suspend fun complete(id: Long)
    suspend fun dismiss(id: Long)
    suspend fun delete(id: Long)

    /** Re-arms all active alarms — used after a device reboot. */
    suspend fun rescheduleAll()
}
