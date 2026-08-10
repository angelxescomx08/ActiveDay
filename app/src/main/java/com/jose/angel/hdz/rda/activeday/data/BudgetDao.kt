package com.jose.angel.hdz.rda.activeday.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget_settings WHERE id = 1")
    fun observeSettings(): Flow<BudgetSettings?>

    @Query("SELECT * FROM budget_settings WHERE id = 1")
    suspend fun getSettings(): BudgetSettings?

    @Upsert
    suspend fun upsertSettings(settings: BudgetSettings)

    @Query("SELECT * FROM budget_periods ORDER BY startMillis DESC LIMIT 1")
    suspend fun getLatestPeriod(): BudgetPeriod?

    @Insert
    suspend fun insertPeriod(period: BudgetPeriod): Long

    @Update
    suspend fun updatePeriod(period: BudgetPeriod)

    @Query("SELECT * FROM budget_periods ORDER BY startMillis DESC")
    fun observePeriods(): Flow<List<BudgetPeriod>>

    @Query("SELECT * FROM budget_expenses WHERE periodId = :periodId ORDER BY dateMillis DESC, id DESC")
    fun observeExpensesForPeriod(periodId: Long): Flow<List<BudgetExpense>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM budget_expenses WHERE periodId = :periodId")
    suspend fun getSpentForPeriod(periodId: Long): Double

    @Insert
    suspend fun insertExpense(expense: BudgetExpense)

    @Delete
    suspend fun deleteExpense(expense: BudgetExpense)

    @Query("DELETE FROM budget_periods")
    suspend fun deleteAllPeriods()

    @Query("DELETE FROM budget_expenses")
    suspend fun deleteAllExpenses()

    @Query("DELETE FROM budget_settings")
    suspend fun deleteAllSettings()
}
