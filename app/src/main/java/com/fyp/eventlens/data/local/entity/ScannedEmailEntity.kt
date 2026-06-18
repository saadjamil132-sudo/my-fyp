package com.fyp.eventlens.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scanned_emails",
    indices = [
        Index(value = ["gmailMessageId"], unique = true),
        Index(value = ["accountEmail"]),
        Index(value = ["receivedAtEpoch"]),
    ]
)
data class ScannedEmailEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gmailMessageId: String,
    val threadId: String?,
    val accountEmail: String,
    val sender: String,
    val subject: String,
    val snippet: String,
    val receivedAtEpoch: Long,
    val status: String,
    val detectedEventCount: Int,
    val errorMessage: String?,
    val scannedAtEpoch: Long,
)
