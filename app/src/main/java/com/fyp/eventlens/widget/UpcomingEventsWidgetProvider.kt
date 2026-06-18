package com.fyp.eventlens.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.fyp.eventlens.R
import com.fyp.eventlens.core.util.formatDayMonth
import com.fyp.eventlens.core.util.formatTime
import com.fyp.eventlens.domain.repository.EventRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Home screen widget showing the next few upcoming events. Tapping it opens the app.
 * Reads straight from the local Room DB via a Hilt entry point, so it works offline.
 */
class UpcomingEventsWidgetProvider : AppWidgetProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetEntryPoint {
        fun eventRepository(): EventRepository
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val repo = EntryPointAccessors
            .fromApplication(context.applicationContext, WidgetEntryPoint::class.java)
            .eventRepository()

        val events = runCatching {
            runBlocking { repo.observeUpcoming(limit = 3).first() }
        }.getOrDefault(emptyList())

        val views = RemoteViews(context.packageName, R.layout.widget_upcoming_events)
        views.setOnClickPendingIntent(R.id.widget_header, launchAppIntent(context))

        if (events.isEmpty()) {
            views.setViewVisibility(R.id.widget_list, View.GONE)
            views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
        } else {
            // Compact summary in the empty TextView slot keeps the widget lightweight
            // without a RemoteViewsService; the list view is reserved for future use.
            views.setViewVisibility(R.id.widget_list, View.GONE)
            views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
            val next = events.first()
            views.setTextViewText(
                R.id.widget_empty,
                "${next.title}\n${next.startTime.formatDayMonth()} · ${next.startTime.formatTime()}"
            )
        }
        views.setOnClickPendingIntent(R.id.widget_empty, launchAppIntent(context))
        manager.updateAppWidget(widgetId, views)
    }

    private fun launchAppIntent(context: Context): PendingIntent {
        val intent = Intent().setClassName(context.packageName, "com.fyp.eventlens.MainActivity")
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    companion object {
        fun requestUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, UpcomingEventsWidgetProvider::class.java)
            )
            val intent = Intent(context, UpcomingEventsWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }
    }
}
