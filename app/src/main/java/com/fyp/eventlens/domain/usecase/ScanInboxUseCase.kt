package com.fyp.eventlens.domain.usecase

import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.repository.AuthRepository
import com.fyp.eventlens.domain.repository.EmailRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Scans the active account's inbox for events over the last [days] days. */
class ScanInboxUseCase @Inject constructor(
    private val emailRepository: EmailRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(days: Int = 7): AppResult<Int> {
        val account = authRepository.observeActiveAccount().first()
            ?: return AppResult.Error("No active Google account connected")
        return emailRepository.scanInbox(account.email, days)
    }
}
