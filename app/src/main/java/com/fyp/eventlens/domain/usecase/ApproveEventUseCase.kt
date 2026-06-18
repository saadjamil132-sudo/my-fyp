package com.fyp.eventlens.domain.usecase

import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventStatus
import com.fyp.eventlens.domain.model.Reminder
import com.fyp.eventlens.domain.repository.AppSettings
import com.fyp.eventlens.domain.repository.CalendarRepository
import com.fyp.eventlens.domain.repository.EventRepository
import com.fyp.eventlens.domain.repository.ReminderRepository
import com.fyp.eventlens.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Approving an event is the pivot point of the app: it marks the event approved,
 * creates a default reminder, and (per user settings) pushes it to the calendars.
 * Encapsulated as a use case so both the Scan screen and the Dashboard can reuse it.
 */
class ApproveEventUseCase @Inject constructor(
    private val eventRepository: EventRepository,
    private val reminderRepository: ReminderRepository,
    private val calendarRepository: CalendarRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(event: Event): AppResult<Unit> = try {
        val settings: AppSettings = settingsRepository.settings.first()

        eventRepository.updateStatus(event.id, EventStatus.APPROVED)

        // Create a default reminder derived from the user's preferred offset.
        val offset = settings.defaultReminderOffset
        reminderRepository.schedule(
            Reminder(
                eventId = event.id,
                triggerAt = event.startTime.minusMinutes(offset.minutesBefore),
                offset = offset,
                priority = event.priority,
                soundUri = settings.defaultAlarmSoundUri,
            )
        )

        if (settings.autoSyncToGoogleCalendar) calendarRepository.syncToGoogle(event)
        if (settings.autoSyncToDeviceCalendar) calendarRepository.syncToDevice(event)

        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Failed to approve event", e)
    }
}
