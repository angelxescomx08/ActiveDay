package com.jose.angel.hdz.rda.activeday

import android.app.Application
import com.jose.angel.hdz.rda.activeday.notification.NotificationHelper

class ActiveDayApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
    }
}
