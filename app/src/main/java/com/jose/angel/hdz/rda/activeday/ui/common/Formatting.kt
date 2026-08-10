package com.jose.angel.hdz.rda.activeday.ui.common

import java.text.SimpleDateFormat
import java.util.Locale

private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

fun formatDate(millis: Long): String = dateFormat.format(millis)

fun formatDateTime(millis: Long): String = dateTimeFormat.format(millis)

fun formatMoney(amount: Double): String {
    val sign = if (amount < 0) "-" else ""
    return "%s$%.2f".format(sign, kotlin.math.abs(amount))
}
