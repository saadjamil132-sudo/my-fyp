package com.fyp.eventlens.data.repository

import com.fyp.eventlens.data.local.dao.AccountDao
import com.fyp.eventlens.data.local.dao.EventDao
import com.fyp.eventlens.data.local.dao.ScannedEmailDao
import com.fyp.eventlens.data.mapper.toDomain
import com.fyp.eventlens.data.mapper.toEntity
import com.fyp.eventlens.data.remote.gmail.GmailDataSource
import com.fyp.eventlens.data.remote.gmail.GmailMessage
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.DetectionStatus
import com.fyp.eventlens.domain.model.Event
import com.fyp.eventlens.domain.model.EventStatus
import com.fyp.eventlens.domain.model.ScannedEmail
import com.fyp.eventlens.domain.repository.AppSettings
import com.fyp.eventlens.domain.repository.EmailContent
import com.fyp.eventlens.domain.repository.EmailRepository
import com.fyp.eventlens.domain.repository.EventDetector
import com.fyp.eventlens.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmailRepositoryImpl @Inject constructor(
    private val gmailDataSource: GmailDataSource,
    private val eventDetector: EventDetector,
    private val scannedEmailDao: ScannedEmailDao,
    private val eventDao: EventDao,
    private val accountDao: AccountDao,
    private val settingsRepository: SettingsRepository,
) : EmailRepository {

    override fun observeScannedEmails(accountEmail: String?): Flow<List<ScannedEmail>> =
        (accountEmail?.let { scannedEmailDao.observeForAccount(it) } ?: scannedEmailDao.observeAll())
            .map { list -> list.map { it.toDomain() } }

    override suspend fun scanInbox(accountEmail: String, days: Int): AppResult<Int> = try {
        val settings = settingsRepository.settings.first()
        val seen = scannedEmailDao.getSeenMessageIds(accountEmail).toSet()
        val messages = gmailDataSource.fetchRecentMessages(accountEmail, days, seen)

        var totalEvents = 0
        for (message in messages) {
            totalEvents += processMessage(accountEmail, message, settings)
        }
        accountDao.updateLastSynced(accountEmail, System.currentTimeMillis())
        AppResult.Success(totalEvents)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Inbox scan failed", e)
    }

    override suspend fun reanalyze(scannedEmailId: Long): AppResult<Int> = try {
        val entity = scannedEmailDao.getById(scannedEmailId)
            ?: return AppResult.Error("Email not found")
        val messages = gmailDataSource.fetchRecentMessages(
            entity.accountEmail, days = 30, excludeIds = emptySet(), maxResults = 5
        ).filter { it.id == entity.gmailMessageId }
        val settings = settingsRepository.settings.first()
        val count = messages.firstOrNull()?.let { processMessage(entity.accountEmail, it, settings) } ?: 0
        AppResult.Success(count)
    } catch (e: Exception) {
        AppResult.Error(e.message ?: "Re-analysis failed", e)
    }

    /** Persists the email row, runs the AI detector, and stores any events found. */
    private suspend fun processMessage(
        accountEmail: String,
        message: GmailMessage,
        settings: AppSettings,
    ): Int {
        val receivedAt = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(message.receivedAtEpochMillis), ZoneId.systemDefault()
        )
        val baseEmail = ScannedEmail(
            gmailMessageId = message.id,
            threadId = message.threadId,
            accountEmail = accountEmail,
            sender = message.sender,
            subject = message.subject,
            snippet = message.snippet,
            receivedAt = receivedAt,
            status = DetectionStatus.ANALYZING,
        )
        val rowId = scannedEmailDao.insert(baseEmail.toEntity())

        val result = eventDetector.detectEvents(
            EmailContent(
                gmailMessageId = message.id,
                accountEmail = accountEmail,
                sender = message.sender,
                subject = message.subject,
                body = message.body,
                receivedAtEpochMillis = message.receivedAtEpochMillis,
            )
        )

        return when (result) {
            is AppResult.Success -> {
                val inserted = persistEvents(result.data, settings)
                scannedEmailDao.update(
                    baseEmail.copy(
                        id = rowId,
                        status = if (inserted > 0) DetectionStatus.EVENT_FOUND else DetectionStatus.NO_EVENT,
                        detectedEventCount = inserted,
                    ).toEntity()
                )
                inserted
            }
            is AppResult.Error -> {
                scannedEmailDao.update(
                    baseEmail.copy(id = rowId, status = DetectionStatus.FAILED, errorMessage = result.message).toEntity()
                )
                0
            }
            AppResult.Loading -> 0
        }
    }

    private suspend fun persistEvents(events: List<Event>, settings: AppSettings): Int {
        var inserted = 0
        for (event in events) {
            val status = if (settings.autoApproveHighConfidence && event.confidence >= 0.85f) {
                EventStatus.APPROVED
            } else {
                EventStatus.DETECTED
            }
            val newId = eventDao.let {
                // upsertIfNew semantics inline to avoid duplicates across scans
                val existing = it.getByDedupeKey(event.dedupeKey)
                if (existing != null) null else it.insert(event.copy(status = status).toEntity())
            }
            if (newId != null) inserted++
        }
        return inserted
    }
}
