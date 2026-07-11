package com.jose.angel.hdz.rda.activeday.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Bit flags for [ExerciseSchedule.daysMask], one bit per weekday. */
object DayFlag {
    const val MONDAY = 1
    const val TUESDAY = 1 shl 1
    const val WEDNESDAY = 1 shl 2
    const val THURSDAY = 1 shl 3
    const val FRIDAY = 1 shl 4
    const val SATURDAY = 1 shl 5
    const val SUNDAY = 1 shl 6

    val ORDERED = listOf(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY)

    /** Maps a [DayFlag] bit to the corresponding java.util.Calendar.DAY_OF_WEEK constant. */
    fun toCalendarDay(flag: Int): Int = when (flag) {
        MONDAY -> java.util.Calendar.MONDAY
        TUESDAY -> java.util.Calendar.TUESDAY
        WEDNESDAY -> java.util.Calendar.WEDNESDAY
        THURSDAY -> java.util.Calendar.THURSDAY
        FRIDAY -> java.util.Calendar.FRIDAY
        SATURDAY -> java.util.Calendar.SATURDAY
        SUNDAY -> java.util.Calendar.SUNDAY
        else -> throw IllegalArgumentException("Unknown day flag: $flag")
    }

    fun fromCalendarDay(calendarDay: Int): Int = when (calendarDay) {
        java.util.Calendar.MONDAY -> MONDAY
        java.util.Calendar.TUESDAY -> TUESDAY
        java.util.Calendar.WEDNESDAY -> WEDNESDAY
        java.util.Calendar.THURSDAY -> THURSDAY
        java.util.Calendar.FRIDAY -> FRIDAY
        java.util.Calendar.SATURDAY -> SATURDAY
        java.util.Calendar.SUNDAY -> SUNDAY
        else -> throw IllegalArgumentException("Unknown calendar day: $calendarDay")
    }
}

@Entity(tableName = "exercise_schedules")
data class ExerciseSchedule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val label: String = "",
    /** Bitmask of [DayFlag] values for the days this schedule is active. */
    val daysMask: Int,
    /** Minutes since midnight, window start (inclusive). */
    val startMinute: Int,
    /** Minutes since midnight, window end (exclusive). */
    val endMinute: Int,
    /** Minutes to wait before the next exercise notification. */
    val workIntervalMinutes: Int = 30,
    /** Minutes the exercise notification/reminder stays relevant before the rest notification fires. */
    val exerciseDurationMinutes: Int = 5,
    val enabled: Boolean = true,
) {
    fun hasDay(flag: Int): Boolean = (daysMask and flag) != 0
}
