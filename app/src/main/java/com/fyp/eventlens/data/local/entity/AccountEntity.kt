package com.fyp.eventlens.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val isPrimary: Boolean,
    val isActive: Boolean,
    val gmailConnected: Boolean,
    val calendarConnected: Boolean,
    val lastSyncedAtEpoch: Long?,
)
