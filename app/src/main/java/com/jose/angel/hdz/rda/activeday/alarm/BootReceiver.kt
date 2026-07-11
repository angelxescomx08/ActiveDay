package com.jose.angel.hdz.rda.activeday.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.jose.angel.hdz.rda.activeday.ActiveDayApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = (appContext as ActiveDayApp).container.repository
                repository.getAllEnabled().forEach { schedule ->
                    AlarmScheduler.scheduleWindowStart(appContext, schedule)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
