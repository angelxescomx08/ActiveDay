package com.jose.angel.hdz.rda.activeday.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Calendar

@Entity(tableName = "budget_settings")
data class BudgetSettings(
    @PrimaryKey
    val id: Int = 1,
    val periodAmount: Double = 0.0,
)

@Entity(tableName = "budget_periods")
data class BudgetPeriod(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startMillis: Long,
    /** Start of the next period; exclusive upper bound of this one. */
    val endMillisExclusive: Long,
    val carryOverIn: Double,
    val closed: Boolean = false,
    val closingAllocated: Double? = null,
    val closingSpent: Double? = null,
    val closingCarryOverOut: Double? = null,
)

@Entity(tableName = "budget_expenses")
data class BudgetExpense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val periodId: Long,
    val amount: Double,
    val note: String = "",
    val dateMillis: Long,
)

/** Computes the fortnightly (1st-15th / 16th-end of month) period boundaries used by budgets. */
object BudgetPeriodCalculator {

    private fun startOfDay(cal: Calendar): Calendar {
        val result = cal.clone() as Calendar
        result.set(Calendar.HOUR_OF_DAY, 0)
        result.set(Calendar.MINUTE, 0)
        result.set(Calendar.SECOND, 0)
        result.set(Calendar.MILLISECOND, 0)
        return result
    }

    /** Returns the [start, endExclusive) millis range of the fortnightly period containing [cal]. */
    fun periodRange(cal: Calendar): Pair<Long, Long> {
        val day = cal.clone() as Calendar
        val dayOfMonth = day.get(Calendar.DAY_OF_MONTH)
        return if (dayOfMonth <= 15) {
            val start = startOfDay(day).apply { set(Calendar.DAY_OF_MONTH, 1) }
            val end = startOfDay(day).apply { set(Calendar.DAY_OF_MONTH, 16) }
            start.timeInMillis to end.timeInMillis
        } else {
            val start = startOfDay(day).apply { set(Calendar.DAY_OF_MONTH, 16) }
            val end = startOfDay(day).apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, 1)
            }
            start.timeInMillis to end.timeInMillis
        }
    }

    /** Returns the range for the period that starts exactly at [startMillis]. */
    fun periodRangeStartingAt(startMillis: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startMillis
        return periodRange(cal)
    }
}
