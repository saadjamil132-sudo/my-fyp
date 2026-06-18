package com.fyp.eventlens.data.repository

import com.fyp.eventlens.data.local.dao.EventDao
import com.fyp.eventlens.data.mapper.toEntity
import com.fyp.eventlens.data.remote.calendar.DeviceCalendarDataSource
import com.fyp.eventlens.data.remote.calendar.GoogleCalendarDataSource
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventStatus
import com.fyp.eventlens.domain.repository.AuthRepository
import com.fyp.eventlens.domain.repository.CalendarRepository
import com.fyp.eventlens.domain.repository.EventRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepositoryImpl @Inject constructor(
    private val googleCalendar: GoogleCalendarDataSource,
    private val deviceCalendar: DeviceCalendarDataSource,
    private val eventRepository: EventRepository,
    private val authRepository: AuthRepository,
    private val eventDao: EventDao,
) : CalendarRepository {

    override suspend fun syncToGoogle(event: Event): AppResult<String> = try {
        if (event.isSyncedToGoogle) {
            AppResult.Success(event.googleCalendarEventId!!)
        } else {
            val account = event.accountEmail
                ?: authRepository.observeActiveAccount().first()?.email
                ?: return AppResult.Error("No account to sync with")
            val remoteId = googleCalendar.insertEvent(account, event)
            persistSynced(event.copy(googleCalendarEventId = remoteId))
            AppResult.Success(remoteId)
        }
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Google Calendar sync failed", e)
    }

    override suspend fun syncToDevice(event: Event): AppResult<Long> = try {
        if (event.isSyncedToDevice) {
            AppResult.Success(event.deviceCalendarEventId!!)
        } else {
            val localId = deviceCalendar.insertEvent(event)
            persistSynced(event.copy(deviceCalendarEventId = localId))
            AppResult.Success(localId)
        }
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Device calendar sync failed", e)
    }

    override suspend fun syncAllPending(): AppResult<Int> = try {
        val pending = eventRepository.getApprovedNotSynced()
        var synced = 0
        for (event in pending) {
            val google = syncToGoogle(event)
            if (google is AppResult.Success) synced++
        }
        AppResult.Success(synced)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Bulk sync failed", e)
    }

    private suspend fun persistSynced(event: Event) {
        val updated = event.copy(status = EventStatus.SYNCED)
        eventDao.update(updated.toEntity())
    }
}
