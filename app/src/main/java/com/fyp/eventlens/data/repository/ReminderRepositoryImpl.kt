package com.fyp.eventlens.data.repository

import com.fyp.eventlens.data.local.converter.DateTimeConverters
import com.fyp.eventlens.data.local.dao.EventDao
import com.fyp.eventlens.data.local.dao.ReminderDao
import com.fyp.eventlens.data.mapper.toDomain
import com.fyp.eventlens.data.mapper.toEntity
import com.fyp.eventlens.domain.model.Reminder
import com.fyp.eventlens.domain.model.ReminderState
import com.fyp.eventlens.domain.repository.ReminderRepository
import com.fyp.eventlens.reminder.AlarmScheduler
import com.fyp.eventlens.reminder.NotificationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val eventDao: EventDao,
    private val alarmScheduler: AlarmScheduler,
    private val notificationHelper: NotificationHelper,
) : ReminderRepository {

    override fun observeByState(state: ReminderState): Flow<List<Reminder>> =
        reminderDao.observeByState(state.name).map { list -> list.map { it.toDomain() } }

    override fun observeForEvent(eventId: Long): Flow<List<Reminder>> =
        reminderDao.observeForEvent(eventId).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Reminder? = reminderDao.getById(id)?.toDomain()

    override suspend fun getAllActive(): List<Reminder> =
        reminderDao.getAllActive().map { it.toDomain() }

    override suspend fun schedule(reminder: Reminder): Long {
        val id = reminderDao.insert(reminder.toEntity())
        val saved = reminder.copy(id = id)
        val event = eventDao.getById(reminder.eventId)
        alarmScheduler.schedule(
            reminder = saved,
            eventTitle = event?.title ?: "Event reminder",
            eventSummary = event?.aiSummary,
        )
        return id
    }

    override suspend fun snooze(id: Long, minutes: Long) {
        val until = LocalDateTime.now().plusMinutes(minutes)
        reminderDao.snooze(id, DateTimeConverters.toEpoch(until))
        reminderDao.getById(id)?.let { entity ->
            val event = eventDao.getById(entity.eventId)
            alarmScheduler.schedule(
                entity.toDomain().copy(triggerAt = until, state = ReminderState.SNOOZED),
                event?.title ?: "Event reminder",
                event?.aiSummary,
            )
        }
    }

    override suspend fun complete(id: Long) {
        reminderDao.updateState(id, ReminderState.COMPLETED.name)
        alarmScheduler.cancel(id)
        notificationHelper.cancel(id)
    }

    override suspend fun dismiss(id: Long) {
        reminderDao.updateState(id, ReminderState.DISMISSED.name)
        alarmScheduler.cancel(id)
        notificationHelper.cancel(id)
    }

    override suspend fun delete(id: Long) {
        alarmScheduler.cancel(id)
        notificationHelper.cancel(id)
        reminderDao.delete(id)
    }

    override suspend fun rescheduleAll() {
        reminderDao.getAllActive().forEach { entity ->
            val event = eventDao.getById(entity.eventId)
            alarmScheduler.schedule(
                entity.toDomain(),
                event?.title ?: "Event reminder",
                event?.aiSummary,
            )
        }
    }
}
