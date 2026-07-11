package com.jose.angel.hdz.rda.activeday.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.jose.angel.hdz.rda.activeday.data.DayFlag
import com.jose.angel.hdz.rda.activeday.data.ExerciseSchedule
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

enum class CyclePhase { START_WINDOW, EXERCISE_START, EXERCISE_END }

object AlarmScheduler {
    private const val TAG = "ActiveDay"

    private fun alarmManager(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /**
     * java.util.TimeZone.getDefault() can get cached with a stale/wrong zone (e.g. "GMT") in a
     * freshly-forked process instead of the device's actual configured zone. Busting the cache
     * before reading the current time avoids computing the wrong day/hour for the whole cycle.
     */
    private fun now(): Calendar {
        TimeZone.setDefault(null)
        return Calendar.getInstance()
    }

    /** All phases share the same request code per schedule, so re-arming naturally replaces
     * whatever phase alarm was previously pending. */
    private fun pendingIntent(context: Context, scheduleId: Long, phase: CyclePhase): PendingIntent {
        val intent = Intent(context, ScheduleAlarmReceiver::class.java).apply {
            action = ScheduleAlarmReceiver.ACTION_ALARM_TICK
            putExtra(ScheduleAlarmReceiver.EXTRA_SCHEDULE_ID, scheduleId)
            putExtra(ScheduleAlarmReceiver.EXTRA_PHASE, phase.name)
        }
        return PendingIntent.getBroadcast(
            context,
            scheduleId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun setExact(context: Context, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        val manager = alarmManager(context)
        val canExact = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
        Log.i(TAG, "setExact triggerAt=${Date(triggerAtMillis)} canScheduleExactAlarms=$canExact")
        try {
            manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } catch (e: SecurityException) {
            Log.w(TAG, "setExactAndAllowWhileIdle denied, falling back to inexact set()", e)
            manager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun cancel(context: Context, scheduleId: Long) {
        alarmManager(context).cancel(pendingIntent(context, scheduleId, CyclePhase.START_WINDOW))
    }

    /** (Re)schedules the next window-start alarm for [schedule], replacing any pending phase alarm. */
    fun scheduleWindowStart(context: Context, schedule: ExerciseSchedule, allowImmediateToday: Boolean = true) {
        if (!schedule.enabled) {
            Log.i(TAG, "scheduleWindowStart schedule=${schedule.id} disabled, cancelling")
            cancel(context, schedule.id)
            return
        }
        val triggerAt = nextWindowStartMillis(schedule, allowImmediateToday)
        if (triggerAt == null) {
            Log.w(TAG, "scheduleWindowStart schedule=${schedule.id} no next occurrence found (daysMask=${schedule.daysMask})")
            return
        }
        Log.i(TAG, "scheduleWindowStart schedule=${schedule.id} triggerAt=${Date(triggerAt)}")
        setExact(context, triggerAt, pendingIntent(context, schedule.id, CyclePhase.START_WINDOW))
    }

    fun scheduleExerciseStart(context: Context, scheduleId: Long, afterMinutes: Int) {
        val triggerAt = System.currentTimeMillis() + afterMinutes * 60_000L
        setExact(context, triggerAt, pendingIntent(context, scheduleId, CyclePhase.EXERCISE_START))
    }

    fun scheduleExerciseEnd(context: Context, scheduleId: Long, afterMinutes: Int) {
        val triggerAt = System.currentTimeMillis() + afterMinutes * 60_000L
        setExact(context, triggerAt, pendingIntent(context, scheduleId, CyclePhase.EXERCISE_END))
    }

    fun isWithinWindowNow(schedule: ExerciseSchedule): Boolean {
        val now = now()
        val nowMinuteOfDay = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val todayFlag = DayFlag.fromCalendarDay(now.get(Calendar.DAY_OF_WEEK))
        val result = schedule.hasDay(todayFlag) && nowMinuteOfDay in schedule.startMinute until schedule.endMinute
        Log.i(
            TAG,
            "isWithinWindowNow schedule=${schedule.id} now=${Date(now.timeInMillis)} tz=${now.timeZone.id} " +
                "dayOfWeek=${now.get(Calendar.DAY_OF_WEEK)} todayFlag=$todayFlag daysMask=${schedule.daysMask} " +
                "hasDay=${schedule.hasDay(todayFlag)} nowMinuteOfDay=$nowMinuteOfDay window=${schedule.startMinute}..${schedule.endMinute} result=$result",
        )
        return result
    }

    /**
     * Next instant this schedule's window should (re)start.
     * If [allowImmediateToday] and today is inside the configured window right now, returns "now"
     * (used when creating/booting a schedule). Otherwise returns the next enabled day's start time,
     * which lets callers force-skip the rest of today (e.g. the "Detener" notification action).
     */
    fun nextWindowStartMillis(schedule: ExerciseSchedule, allowImmediateToday: Boolean = true): Long? {
        if (schedule.daysMask == 0) return null
        val now = now()

        if (allowImmediateToday && isWithinWindowNow(schedule)) {
            return now.timeInMillis
        }

        val startOffset = if (allowImmediateToday) 0 else 1
        for (offset in startOffset..7) {
            val candidate = now.clone() as Calendar
            candidate.add(Calendar.DAY_OF_YEAR, offset)
            val flag = DayFlag.fromCalendarDay(candidate.get(Calendar.DAY_OF_WEEK))
            if (!schedule.hasDay(flag)) continue
            candidate.set(Calendar.HOUR_OF_DAY, schedule.startMinute / 60)
            candidate.set(Calendar.MINUTE, schedule.startMinute % 60)
            candidate.set(Calendar.SECOND, 0)
            candidate.set(Calendar.MILLISECOND, 0)
            if (candidate.timeInMillis > now.timeInMillis) {
                return candidate.timeInMillis
            }
        }
        return null
    }
}
