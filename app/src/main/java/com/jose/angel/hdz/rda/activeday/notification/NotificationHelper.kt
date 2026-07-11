package com.jose.angel.hdz.rda.activeday.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.jose.angel.hdz.rda.activeday.MainActivity
import com.jose.angel.hdz.rda.activeday.R
import com.jose.angel.hdz.rda.activeday.alarm.ScheduleAlarmReceiver
import com.jose.angel.hdz.rda.activeday.data.ExerciseSchedule

object NotificationHelper {
    private const val TAG = "ActiveDay"

    private fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }
    const val CHANNEL_EXERCISE = "exercise_reminders"
    const val CHANNEL_REST = "rest_reminders"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_EXERCISE,
                context.getString(R.string.channel_exercise_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.channel_exercise_description)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REST,
                context.getString(R.string.channel_rest_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.channel_rest_description)
            },
        )
    }

    private fun exerciseNotificationId(scheduleId: Long): Int = (scheduleId * 10 + 1).toInt()

    private fun restNotificationId(scheduleId: Long): Int = (scheduleId * 10 + 2).toInt()

    fun showExerciseNotification(context: Context, schedule: ExerciseSchedule) {
        val contentIntent = PendingIntent.getActivity(
            context,
            exerciseNotificationId(schedule.id),
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getBroadcast(
            context,
            exerciseNotificationId(schedule.id),
            Intent(context, ScheduleAlarmReceiver::class.java).apply {
                action = ScheduleAlarmReceiver.ACTION_STOP_CYCLE
                putExtra(ScheduleAlarmReceiver.EXTRA_SCHEDULE_ID, schedule.id)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val title = schedule.label.ifBlank { context.getString(R.string.app_name) }
        val notification = NotificationCompat.Builder(context, CHANNEL_EXERCISE)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(context.getString(R.string.notification_exercise_title, title))
            .setContentText(
                context.getString(
                    R.string.notification_exercise_text,
                    schedule.exerciseDurationMinutes,
                ),
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                context.getString(R.string.notification_action_stop),
                stopIntent,
            )
            .build()
        Log.i(TAG, "showExerciseNotification schedule=${schedule.id} hasPermission=${hasNotificationPermission(context)}")
        if (hasNotificationPermission(context)) {
            NotificationManagerCompat.from(context).notify(exerciseNotificationId(schedule.id), notification)
        }
    }

    fun showRestNotification(context: Context, schedule: ExerciseSchedule) {
        val title = schedule.label.ifBlank { context.getString(R.string.app_name) }
        val notification = NotificationCompat.Builder(context, CHANNEL_REST)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(context.getString(R.string.notification_rest_title))
            .setContentText(context.getString(R.string.notification_rest_text, title))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()
        Log.i(TAG, "showRestNotification schedule=${schedule.id} hasPermission=${hasNotificationPermission(context)}")
        if (hasNotificationPermission(context)) {
            NotificationManagerCompat.from(context).notify(restNotificationId(schedule.id), notification)
        }
        NotificationManagerCompat.from(context).cancel(exerciseNotificationId(schedule.id))
    }

    fun cancelExerciseNotification(context: Context, scheduleId: Long) {
        NotificationManagerCompat.from(context).cancel(exerciseNotificationId(scheduleId))
    }
}
