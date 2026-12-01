package com.anas.wird

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class PrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    companion object {
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = android.content.ComponentName(context, PrayerWidgetProvider::class.java)
            manager.getAppWidgetIds(component).forEach { updateWidget(context, manager, it) }
        }
        fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val prefs = context.getSharedPreferences("wird_local", Context.MODE_PRIVATE)
            val today = LocalDate.now(PRAYER_ZONE)
            val now = LocalTime.now(PRAYER_ZONE)
            val nowDateTime = LocalDateTime.now(PRAYER_ZONE)
            val prayers = PrayerTimes.forDate(today, prayerOffsets(prefs))
            val next = prayers.firstOrNull { LocalTime.parse(it.second).isAfter(now) }
                ?: PrayerTimes.forDate(today.plusDays(1), prayerOffsets(prefs)).first()
            val name = next.first
            val time = LocalTime.parse(next.second)
            val date = if (prayers.any { it.first == name && it.second == next.second && LocalTime.parse(it.second).isAfter(now) }) today else today.plusDays(1)
            val remaining = java.time.Duration.between(nowDateTime, date.atTime(time)).toMinutes().coerceAtLeast(0)
            val hours = remaining / 60
            val minutes = remaining % 60

            val views = RemoteViews(context.packageName, R.layout.prayer_widget)
            views.setTextViewText(R.id.widget_prayer_name, name)
            views.setTextViewText(R.id.widget_prayer_time, time.format(DateTimeFormatter.ofPattern("HH:mm")))
            views.setTextViewText(R.id.widget_countdown, "متبقي $hours س و $minutes د")
            views.setTextViewText(R.id.widget_date, today.format(DateTimeFormatter.ofPattern("EEEE، d MMMM", java.util.Locale("ar"))))
            val open = PendingIntent.getActivity(
                context, 7401, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            manager.updateAppWidget(id, views)
        }
    }
}