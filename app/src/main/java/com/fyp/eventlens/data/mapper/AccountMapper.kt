package com.fyp.eventlens.data.mapper

import com.fyp.eventlens.data.local.entity.AccountEntity
import com.fyp.eventlens.domain.model.UserAccount

fun AccountEntity.toDomain(): UserAccount = UserAccount(
    email = email,
    displayName = displayName,
    photoUrl = photoUrl,
    isPrimary = isPrimary,
    gmailConnected = gmailConnected,
    calendarConnected = calendarConnected,
    lastSyncedAtEpochMillis = lastSyncedAtEpoch,
)

fun UserAccount.toEntity(isActive: Boolean): AccountEntity = AccountEntity(
    email = email,
    displayName = displayName,
    photoUrl = photoUrl,
    isPrimary = isPrimary,
    isActive = isActive,
    gmailConnected = gmailConnected,
    calendarConnected = calendarConnected,
    lastSyncedAtEpoch = lastSyncedAtEpochMillis,
)
