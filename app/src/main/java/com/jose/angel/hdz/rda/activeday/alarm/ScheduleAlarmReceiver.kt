package com.jose.angel.hdz.rda.activeday.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.jose.angel.hdz.rda.activeday.ActiveDayApp
import com.jose.angel.hdz.rda.activeday.notification.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ScheduleAlarmReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "ActiveDay"
        const val ACTION_ALARM_TICK = "com.jose.angel.hdz.rda.activeday.action.ALARM_TICK"
        const val ACTION_STOP_CYCLE = "com.jose.angel.hdz.rda.activeday.action.STOP_CYCLE"
        const val EXTRA_SCHEDULE_ID = "schedule_id"
        const val EXTRA_PHASE = "phase"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(EXTRA_SCHEDULE_ID, -1L)
        Log.i(TAG, "onReceive action=${intent.action} phase=${intent.getStringExtra(EXTRA_PHASE)} scheduleId=$scheduleId")
        if (scheduleId < 0) return
        val action = intent.action
        val phaseName = intent.getStringExtra(EXTRA_PHASE)
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handle(appContext, action, phaseName, scheduleId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handle(context: Context, action: String?, phaseName: String?, scheduleId: Long) {
        val repository = (context as ActiveDayApp).container.repository
        val schedule = repository.getById(scheduleId)
        if (schedule == null) {
            Log.w(TAG, "handle scheduleId=$scheduleId not found in db")
            return
        }
        if (!schedule.enabled) {
            Log.i(TAG, "handle scheduleId=$scheduleId disabled, ignoring")
            return
        }
        Log.i(TAG, "handle scheduleId=$scheduleId action=$action phase=$phaseName isWithinWindow=${AlarmScheduler.isWithinWindowNow(schedule)}")

        when (action) {
            ACTION_STOP_CYCLE -> {
                NotificationHelper.cancelExerciseNotification(context, scheduleId)
                AlarmScheduler.scheduleWindowStart(context, schedule, allowImmediateToday = false)
            }
            ACTION_ALARM_TICK -> when (phaseName?.let { CyclePhase.valueOf(it) }) {
                CyclePhase.START_WINDOW -> {
                    if (AlarmScheduler.isWithinWindowNow(schedule)) {
                        AlarmScheduler.scheduleExerciseStart(context, scheduleId, schedule.workIntervalMinutes)
                    } else {
                        AlarmScheduler.scheduleWindowStart(context, schedule)
                    }
                }
                CyclePhase.EXERCISE_START -> {
                    if (AlarmScheduler.isWithinWindowNow(schedule)) {
                        NotificationHelper.showExerciseNotification(context, schedule)
                        AlarmScheduler.scheduleExerciseEnd(context, scheduleId, schedule.exerciseDurationMinutes)
                    } else {
                        AlarmScheduler.scheduleWindowStart(context, schedule)
                    }
                }
                CyclePhase.EXERCISE_END -> {
                    NotificationHelper.showRestNotification(context, schedule)
                    if (AlarmScheduler.isWithinWindowNow(schedule)) {
                        AlarmScheduler.scheduleExerciseStart(context, scheduleId, schedule.workIntervalMinutes)
                    } else {
                        AlarmScheduler.scheduleWindowStart(context, schedule)
                    }
                }
                null -> Unit
            }
        }
    }
}
