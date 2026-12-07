package com.noorcalendar.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.noorcalendar.app.MainActivity
import com.noorcalendar.app.calendar.CalendarEngine
import com.noorcalendar.app.data.AppLanguage
import com.noorcalendar.app.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DateNotificationService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        serviceScope.launch {
            val settings = SettingsStore(applicationContext).settingsFlow.first()
            if (!settings.showNotificationDate) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return@launch
            }
            val notification = buildDateNotification(
                context = applicationContext,
                isPs = settings.language == AppLanguage.PS,
                hijriOffset = settings.hijriOffset,
                showOnLockScreen = settings.showOnLockScreen
            )
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "نور کلینډر نېټه / Calendar Date",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows Shamsi, Qamari, and Gregorian date in notification bar and lock screen"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "noor_calendar_date_channel"
        const val NOTIFICATION_ID = 1405

        fun syncService(context: Context, enabled: Boolean) {
            val intent = Intent(context, DateNotificationService::class.java)
            if (enabled) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } else {
                context.stopService(intent)
            }
        }

        fun buildDateNotification(
            context: Context,
            isPs: Boolean,
            hijriOffset: Int,
            showOnLockScreen: Boolean
        ): Notification {
            val jdn = CalendarEngine.getTodayJdn()
            val bundle = CalendarEngine.convertFromJdn(jdn, hijriOffset)
            val shamsiStr = CalendarEngine.formatSlashDate(bundle.shamsi, isPs)
            val qamariStr = CalendarEngine.formatSlashDate(bundle.qamari, isPs)
            val gregorianStr = CalendarEngine.formatSlashDate(bundle.gregorian, isPs)

            val launchIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
                .setContentTitle(if (isPs) "شمسی: $shamsiStr" else "Shamsi: $shamsiStr")
                .setContentText(
                    if (isPs) "قمری: $qamariStr  |  میلادی: $gregorianStr"
                    else "Qamari: $qamariStr  |  Gregorian: $gregorianStr"
                )
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(launchIntent)
                .setVisibility(
                    if (showOnLockScreen) NotificationCompat.VISIBILITY_PUBLIC
                    else NotificationCompat.VISIBILITY_PRIVATE
                )
                .build()
        }
    }
}
