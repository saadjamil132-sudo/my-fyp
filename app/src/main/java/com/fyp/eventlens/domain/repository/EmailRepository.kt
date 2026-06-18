package com.fyp.eventlens.domain.repository

import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.model.ScannedEmail
import kotlinx.coroutines.flow.Flow

interface EmailRepository {
    fun observeScannedEmails(accountEmail: String? = null): Flow<List<ScannedEmail>>

    /**
     * Pulls messages from the last [days] days, runs the AI detector on any that
     * haven't been seen before, persists detected events, and returns how many
     * new events were found. Safe to call repeatedly — already-scanned messages
     * are skipped.
     */
    suspend fun scanInbox(accountEmail: String, days: Int = 7): AppResult<Int>

    suspend fun reanalyze(scannedEmailId: Long): AppResult<Int>
}
