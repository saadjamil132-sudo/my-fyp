package com.fyp.eventlens.core.util

object Constants {
    const val REMINDER_NOTIFICATION_CHANNEL = "event_reminders"
    const val SYNC_NOTIFICATION_CHANNEL = "background_sync"

    const val SYNC_WORK_NAME = "periodic_inbox_scan"

    // Extras passed to the alarm receiver / notification actions
    const val EXTRA_REMINDER_ID = "extra_reminder_id"
    const val EXTRA_EVENT_ID = "extra_event_id"
    const val EXTRA_EVENT_TITLE = "extra_event_title"
    const val EXTRA_EVENT_SUMMARY = "extra_event_summary"

    const val ACTION_SNOOZE = "com.fyp.eventlens.ACTION_SNOOZE"
    const val ACTION_COMPLETE = "com.fyp.eventlens.ACTION_COMPLETE"
    const val ACTION_ALARM = "com.fyp.eventlens.ACTION_ALARM"

    const val DEFAULT_SNOOZE_MINUTES = 10L

    // OAuth scopes requested from Google
    const val SCOPE_GMAIL_READONLY = "https://www.googleapis.com/auth/gmail.readonly"
    const val SCOPE_CALENDAR = "https://www.googleapis.com/auth/calendar.events"
}
