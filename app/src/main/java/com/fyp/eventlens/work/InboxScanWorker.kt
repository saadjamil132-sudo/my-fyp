package com.fyp.eventlens.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fyp.eventlens.domain.model.AppResult
import com.fyp.eventlens.domain.repository.CalendarRepository
import com.fyp.eventlens.domain.repository.SettingsRepository
import com.fyp.eventlens.domain.usecase.ScanInboxUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * Periodic, battery-friendly inbox scan run by WorkManager. Scans the last 7 days,
 * then syncs any auto-approved events. Constraints (network + battery-not-low) are
 * applied where it is scheduled, so this just does the work.
 */
@HiltWorker
class InboxScanWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val scanInbox: ScanInboxUseCase,
    private val calendarRepository: CalendarRepository,
    private val settingsRepository: SettingsRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = settingsRepository.settings.first()
        if (!settings.backgroundScanEnabled) return Result.success()

        return when (scanInbox(days = 7)) {
            is AppResult.Success -> {
                if (settings.autoSyncToGoogleCalendar) calendarRepository.syncAllPending()
                Result.success()
            }
            is AppResult.Error -> Result.retry()
            AppResult.Loading -> Result.retry()
        }
    }
}
