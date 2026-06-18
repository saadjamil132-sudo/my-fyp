package com.fyp.eventlens.data.mapper

import com.fyp.eventlens.data.local.converter.DateTimeConverters.fromEpoch
import com.fyp.eventlens.data.local.converter.DateTimeConverters.toEpoch
import com.fyp.eventlens.data.local.entity.ReminderEntity
import com.fyp.eventlens.domain.model.EventPriority
import com.fyp.eventlens.domain.model.Reminder
import com.fyp.eventlens.domain.model.ReminderOffset
import com.fyp.eventlens.domain.model.ReminderRecurrence
import com.fyp.eventlens.domain.model.ReminderState

fun ReminderEntity.toDomain(): Reminder = Reminder(
    id = id,
    eventId = eventId,
    triggerAt = fromEpoch(triggerAtEpoch),
    offset = ReminderOffset.fromMinutes(offsetMinutes),
    recurrence = runCatching { ReminderRecurrence.valueOf(recurrence) }.getOrDefault(ReminderRecurrence.NONE),
    priority = EventPriority.fromString(priority),
    soundUri = soundUri,
    vibrate = vibrate,
    state = runCatching { ReminderState.valueOf(state) }.getOrDefault(ReminderState.ACTIVE),
    snoozedUntil = snoozedUntilEpoch?.let(::fromEpoch),
    createdAt = fromEpoch(createdAtEpoch),
)

fun Reminder.toEntity(): ReminderEntity = ReminderEntity(
    id = id,
    eventId = eventId,
    triggerAtEpoch = toEpoch(triggerAt),
    offsetMinutes = offset.minutesBefore,
    recurrence = recurrence.name,
    priority = priority.name,
    soundUri = soundUri,
    vibrate = vibrate,
    state = state.name,
    snoozedUntilEpoch = snoozedUntil?.let(::toEpoch),
    createdAtEpoch = toEpoch(createdAt),
)
