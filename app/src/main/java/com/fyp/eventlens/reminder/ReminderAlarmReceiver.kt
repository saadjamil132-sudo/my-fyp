package com.fyp.eventlens.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.fyp.eventlens.core.util.Constants
import com.fyp.eventlens.domain.model.EventPriority
import com.fyp.eventlens.domain.repository.ReminderRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Receives alarm broadcasts and notification action taps (snooze / done).
 * Uses a goAsync() pending result so the short DB work completes reliably.
 */
@AndroidEntryPoint
class ReminderAlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var reminderRepository: ReminderRepository

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(Constants.EXTRA_REMINDER_ID, -1L)
        if (reminderId == -1L) return
        val eventId = intent.getLongExtra(Constants.EXTRA_EVENT_ID, -1L)
        val pending = goAsync()

        CoroutineScope(Dispatchers.Default).launch {
            try {
                when (intent.action) {
                    Constants.ACTION_SNOOZE -> {
                        notificationHelper.cancel(reminderId)
                        reminderRepository.snooze(reminderId, Constants.DEFAULT_SNOOZE_MINUTES)
                    }
                    Constants.ACTION_COMPLETE -> {
                        notificationHelper.cancel(reminderId)
                        reminderRepository.complete(reminderId)
                    }
                    else -> {
                        val title = intent.getStringExtra(Constants.EXTRA_EVENT_TITLE) ?: "Event reminder"
                        val summary = intent.getStringExtra(Constants.EXTRA_EVENT_SUMMARY)
                        val reminder = reminderRepository.getById(reminderId)
                        notificationHelper.showReminder(
                            reminderId = reminderId,
                            eventId = eventId,
                            title = title,
                            summary = summary,
                            priority = reminder?.priority ?: EventPriority.NORMAL,
                            soundUri = reminder?.soundUri,
                        )
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }
}
