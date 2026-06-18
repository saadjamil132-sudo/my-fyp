package com.fyp.eventlens.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("eventId"), Index("state"), Index("triggerAtEpoch")]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: Long,
    val triggerAtEpoch: Long,
    val offsetMinutes: Long,
    val recurrence: String,
    val priority: String,
    val soundUri: String?,
    val vibrate: Boolean,
    val state: String,
    val snoozedUntilEpoch: Long?,
    val createdAtEpoch: Long,
)
