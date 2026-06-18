package com.fyp.eventlens.domain.model

/** A connected Google account. Supports the multi-account requirement. */
data class UserAccount(
    val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val isPrimary: Boolean = false,
    val gmailConnected: Boolean = true,
    val calendarConnected: Boolean = true,
    val lastSyncedAtEpochMillis: Long? = null,
)
