package com.jose.angel.hdz.rda.activeday

import android.content.Context
import com.jose.angel.hdz.rda.activeday.data.AppDatabase
import com.jose.angel.hdz.rda.activeday.data.ScheduleRepository

class AppContainer(context: Context) {
    val repository: ScheduleRepository by lazy {
        ScheduleRepository(AppDatabase.getInstance(context).scheduleDao())
    }
}
