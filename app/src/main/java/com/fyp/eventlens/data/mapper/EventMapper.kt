package com.fyp.eventlens.data.mapper

import com.fyp.eventlens.data.local.converter.DateTimeConverters.fromEpoch
import com.fyp.eventlens.data.local.converter.DateTimeConverters.toEpoch
import com.fyp.eventlens.data.local.entity.EventEntity
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventCategory
import com.fyp.eventlens.domain.model.EventPriority
import com.fyp.eventlens.domain.model.EventStatus
import com.fyp.eventlens.domain.model.MeetingPlatform

fun EventEntity.toDomain(): Event = Event(
    id = id,
    title = title,
    description = description,
    startTime = fromEpoch(startTimeEpoch),
    endTime = endTimeEpoch?.let(::fromEpoch),
    isAllDay = isAllDay,
    location = location,
    meetingLink = meetingLink,
    meetingPlatform = runCatching { MeetingPlatform.valueOf(meetingPlatform) }.getOrDefault(MeetingPlatform.NONE),
    organizer = organizer,
    notes = notes,
    category = EventCategory.fromString(category),
    priority = EventPriority.fromString(priority),
    status = runCatching { EventStatus.valueOf(status) }.getOrDefault(EventStatus.DETECTED),
    confidence = confidence,
    aiSummary = aiSummary,
    sourceEmailId = sourceEmailId,
    accountEmail = accountEmail,
    googleCalendarEventId = googleCalendarEventId,
    deviceCalendarEventId = deviceCalendarEventId,
    createdAt = fromEpoch(createdAtEpoch),
    updatedAt = fromEpoch(updatedAtEpoch),
)

fun Event.toEntity(): EventEntity = EventEntity(
    id = id,
    title = title,
    description = description,
    startTimeEpoch = toEpoch(startTime),
    endTimeEpoch = endTime?.let(::toEpoch),
    isAllDay = isAllDay,
    location = location,
    meetingLink = meetingLink,
    meetingPlatform = meetingPlatform.name,
    organizer = organizer,
    notes = notes,
    category = category.name,
    priority = priority.name,
    status = status.name,
    confidence = confidence,
    aiSummary = aiSummary,
    sourceEmailId = sourceEmailId,
    accountEmail = accountEmail,
    googleCalendarEventId = googleCalendarEventId,
    deviceCalendarEventId = deviceCalendarEventId,
    dedupeKey = dedupeKey,
    createdAtEpoch = toEpoch(createdAt),
    updatedAtEpoch = toEpoch(updatedAt),
)
