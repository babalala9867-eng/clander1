package com.noorcalendar.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.noorcalendar.app.MainActivity
import com.noorcalendar.app.R
import com.noorcalendar.app.calendar.CalendarEngine

class CalendarWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val jdn = CalendarEngine.getTodayJdn()
        val bundle = CalendarEngine.convertFromJdn(jdn, 0)
        val shamsi = CalendarEngine.formatSlashDate(bundle.shamsi, true)
        val qamari = CalendarEngine.formatSlashDate(bundle.qamari, true)
        val gregorian = CalendarEngine.formatSlashDate(bundle.gregorian, false)

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        appWidgetIds.forEach { widgetId ->
            val views = RemoteViews(context.packageName, R.layout.calendar_widget).apply {
                setTextViewText(R.id.widget_title, "شمسی: $shamsi")
                setTextViewText(R.id.widget_sub, "قمری: $qamari  |  $gregorian")
                setOnClickPendingIntent(R.id.widget_title, pendingIntent)
            }
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
