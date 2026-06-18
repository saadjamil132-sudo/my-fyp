package com.fyp.eventlens.data.mapper

import com.fyp.eventlens.data.local.converter.DateTimeConverters.fromEpoch
import com.fyp.eventlens.data.local.converter.DateTimeConverters.toEpoch
import com.fyp.eventlens.data.local.entity.ScannedEmailEntity
import com.fyp.eventlens.domain.model.DetectionStatus
import com.fyp.eventlens.domain.model.ScannedEmail

fun ScannedEmailEntity.toDomain(): ScannedEmail = ScannedEmail(
    id = id,
    gmailMessageId = gmailMessageId,
    threadId = threadId,
    accountEmail = accountEmail,
    sender = sender,
    subject = subject,
    snippet = snippet,
    receivedAt = fromEpoch(receivedAtEpoch),
    status = runCatching { DetectionStatus.valueOf(status) }.getOrDefault(DetectionStatus.PENDING),
    detectedEventCount = detectedEventCount,
    errorMessage = errorMessage,
    scannedAt = fromEpoch(scannedAtEpoch),
)

fun ScannedEmail.toEntity(): ScannedEmailEntity = ScannedEmailEntity(
    id = id,
    gmailMessageId = gmailMessageId,
    threadId = threadId,
    accountEmail = accountEmail,
    sender = sender,
    subject = subject,
    snippet = snippet,
    receivedAtEpoch = toEpoch(receivedAt),
    status = status.name,
    detectedEventCount = detectedEventCount,
    errorMessage = errorMessage,
    scannedAtEpoch = toEpoch(scannedAt),
)
