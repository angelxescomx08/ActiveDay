package com.jose.angel.hdz.rda.activeday.ui.schedule

import com.jose.angel.hdz.rda.activeday.data.DayFlag

fun formatMinuteOfDay(minute: Int): String {
    val hour = minute / 60
    val min = minute % 60
    return "%02d:%02d".format(hour, min)
}

val DAY_LABELS = listOf("L", "M", "X", "J", "V", "S", "D")

fun dayLabel(flag: Int): String = when (flag) {
    DayFlag.MONDAY -> "L"
    DayFlag.TUESDAY -> "M"
    DayFlag.WEDNESDAY -> "X"
    DayFlag.THURSDAY -> "J"
    DayFlag.FRIDAY -> "V"
    DayFlag.SATURDAY -> "S"
    DayFlag.SUNDAY -> "D"
    else -> "?"
}
