package com.fyp.eventlens.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.fyp.eventlens.R
import com.fyp.eventlens.core.util.Constants
import com.fyp.eventlens.domain.model.EventPriority
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Creates channels and posts reminder/alarm notifications with snooze & done actions. */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val manager = NotificationManagerCompat.from(context)

    fun ensureChannels() {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                Constants.REMINDER_NOTIFICATION_CHANNEL,
                context.getString(R.string.reminder_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.reminder_channel_desc)
                enableVibration(true)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    null
                )
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                Constants.SYNC_NOTIFICATION_CHANNEL,
                context.getString(R.string.sync_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = context.getString(R.string.sync_channel_desc) }
        )
    }

    fun showReminder(
        reminderId: Long,
        eventId: Long,
        title: String,
        summary: String?,
        priority: EventPriority,
        soundUri: String?,
    ) {
        val openIntent = PendingIntent.getActivity(
            context, eventId.toInt(),
            Intent(context, Class.forName("com.fyp.eventlens.MainActivity")).apply {
                putExtra(Constants.EXTRA_EVENT_ID, eventId)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, Constants.REMINDER_NOTIFICATION_CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(summary ?: "Upcoming event reminder")
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary ?: title))
            .setPriority(priority.toNotificationPriority())
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .setSound(soundUri?.let(Uri::parse) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            .addAction(0, "Snooze", actionIntent(Constants.ACTION_SNOOZE, reminderId, eventId))
            .addAction(0, "Done", actionIntent(Constants.ACTION_COMPLETE, reminderId, eventId))
            .build()

        if (hasPermission()) manager.notify(reminderId.toInt(), notification)
    }

    fun cancel(reminderId: Long) = manager.cancel(reminderId.toInt())

    private fun actionIntent(action: String, reminderId: Long, eventId: Long): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            this.action = action
            putExtra(Constants.EXTRA_REMINDER_ID, reminderId)
            putExtra(Constants.EXTRA_EVENT_ID, eventId)
        }
        return PendingIntent.getBroadcast(
            context, (action.hashCode() + reminderId).toInt(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun hasPermission(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    private fun EventPriority.toNotificationPriority(): Int = when (this) {
        EventPriority.URGENT, EventPriority.HIGH -> NotificationCompat.PRIORITY_HIGH
        EventPriority.NORMAL -> NotificationCompat.PRIORITY_DEFAULT
        EventPriority.LOW -> NotificationCompat.PRIORITY_LOW
    }
}
