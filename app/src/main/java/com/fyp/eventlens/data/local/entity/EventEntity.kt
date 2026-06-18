package com.fyp.eventlens.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "events",
    indices = [
        Index(value = ["dedupeKey"], unique = true),
        Index(value = ["startTimeEpoch"]),
        Index(value = ["status"]),
    ]
)
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String?,
    val startTimeEpoch: Long,
    val endTimeEpoch: Long?,
    val isAllDay: Boolean,
    val location: String?,
    val meetingLink: String?,
    val meetingPlatform: String,
    val organizer: String?,
    val notes: String?,
    val category: String,
    val priority: String,
    val status: String,
    val confidence: Float,
    val aiSummary: String?,
    val sourceEmailId: String?,
    val accountEmail: String?,
    val googleCalendarEventId: String?,
    val deviceCalendarEventId: Long?,
    val dedupeKey: String,
    val createdAtEpoch: Long,
    val updatedAtEpoch: Long,
)
