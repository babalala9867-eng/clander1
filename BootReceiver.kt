package com.noorcalendar.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.noorcalendar.app.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        CoroutineScope(Dispatchers.Default).launch {
            val settings = SettingsStore(context).settingsFlow.first()
            if (settings.showNotificationDate) {
                DateNotificationService.syncService(context, true)
            }
        }
    }
}
