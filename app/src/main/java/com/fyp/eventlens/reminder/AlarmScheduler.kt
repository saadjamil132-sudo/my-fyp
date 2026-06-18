package com.fyp.eventlens.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.fyp.eventlens.core.util.Constants
import com.fyp.eventlens.domain.model.Reminder
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Schedules and cancels exact alarms for reminders using [AlarmManager].
 * Uses setAlarmClock so reminders fire reliably even in Doze, matching the
 * "integrate with Android alarms" requirement.
 */
@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(reminder: Reminder, eventTitle: String, eventSummary: String?) {
        val triggerAtMillis = reminder.triggerAt
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        // If the trigger time is already in the past, don't schedule (handled as missed).
        if (triggerAtMillis <= System.currentTimeMillis()) return

        val pendingIntent = buildPendingIntent(reminder, eventTitle, eventSummary)

        // Respect the OS exact-alarm permission gate on Android 12+.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            return
        }

        val showIntent = PendingIntent.getActivity(
            context, reminder.id.toInt(),
            Intent(context, Class.forName("com.fyp.eventlens.MainActivity")),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmManager.setAlarmClock(
            AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
            pendingIntent
        )
    }

    fun cancel(reminderId: Long) {
        alarmManager.cancel(
            PendingIntent.getBroadcast(
                context, reminderId.toInt(), alarmIntent(),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_UPDATE_CURRENT
            ) ?: return
        )
    }

    private fun buildPendingIntent(
        reminder: Reminder,
        eventTitle: String,
        eventSummary: String?,
    ): PendingIntent {
        val intent = alarmIntent().apply {
            putExtra(Constants.EXTRA_REMINDER_ID, reminder.id)
            putExtra(Constants.EXTRA_EVENT_ID, reminder.eventId)
            putExtra(Constants.EXTRA_EVENT_TITLE, eventTitle)
            putExtra(Constants.EXTRA_EVENT_SUMMARY, eventSummary)
        }
        return PendingIntent.getBroadcast(
            context, reminder.id.toInt(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun alarmIntent() = Intent(context, ReminderAlarmReceiver::class.java).apply {
        action = Constants.ACTION_ALARM
    }
}
