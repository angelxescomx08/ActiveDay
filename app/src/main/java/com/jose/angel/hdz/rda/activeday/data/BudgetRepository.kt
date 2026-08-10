package com.jose.angel.hdz.rda.activeday.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class BudgetRepository(private val dao: BudgetDao) {

    fun observeSettings(): Flow<BudgetSettings?> = dao.observeSettings()

    fun observePeriods(): Flow<List<BudgetPeriod>> = dao.observePeriods()

    fun observeExpensesForPeriod(periodId: Long): Flow<List<BudgetExpense>> =
        dao.observeExpensesForPeriod(periodId)

    suspend fun setPeriodAmount(amount: Double) {
        dao.upsertSettings(BudgetSettings(periodAmount = amount))
    }

    /**
     * Returns the currently open [BudgetPeriod] for "now", closing and rolling over any
     * past-due periods first so unspent (or overspent) balances carry forward correctly.
     */
    suspend fun ensureCurrentPeriod(now: Long = System.currentTimeMillis()): BudgetPeriod {
        var period = dao.getLatestPeriod()
        if (period == null) {
            val (start, end) = BudgetPeriodCalculator.periodRange(Calendar.getInstance().apply { timeInMillis = now })
            val created = BudgetPeriod(startMillis = start, endMillisExclusive = end, carryOverIn = 0.0)
            val id = dao.insertPeriod(created)
            return created.copy(id = id)
        }

        while (now >= period!!.endMillisExclusive) {
            val settings = dao.getSettings() ?: BudgetSettings()
            val spent = dao.getSpentForPeriod(period.id)
            val allocated = settings.periodAmount + period.carryOverIn
            val carryOverOut = allocated - spent
            dao.updatePeriod(
                period.copy(
                    closed = true,
                    closingAllocated = allocated,
                    closingSpent = spent,
                    closingCarryOverOut = carryOverOut,
                ),
            )
            val (start, end) = BudgetPeriodCalculator.periodRangeStartingAt(period.endMillisExclusive)
            val next = BudgetPeriod(startMillis = start, endMillisExclusive = end, carryOverIn = carryOverOut)
            val id = dao.insertPeriod(next)
            period = next.copy(id = id)
        }
        return period
    }

    suspend fun addExpense(amount: Double, note: String) {
        val period = ensureCurrentPeriod()
        dao.insertExpense(
            BudgetExpense(
                periodId = period.id,
                amount = amount,
                note = note,
                dateMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteExpense(expense: BudgetExpense) = dao.deleteExpense(expense)

    suspend fun resetAll() {
        dao.deleteAllExpenses()
        dao.deleteAllPeriods()
        dao.deleteAllSettings()
    }
}
