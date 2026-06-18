package com.fyp.eventlens.domain.usecase

import com.fyp.eventlens.domain.repository.ReminderRepository
import javax.inject.Inject

class SnoozeReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository,
) {
    suspend operator fun invoke(reminderId: Long, minutes: Long = 10) {
        reminderRepository.snooze(reminderId, minutes)
    }
}
