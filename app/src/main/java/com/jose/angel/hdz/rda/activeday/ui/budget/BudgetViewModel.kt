package com.jose.angel.hdz.rda.activeday.ui.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jose.angel.hdz.rda.activeday.ActiveDayApp
import com.jose.angel.hdz.rda.activeday.data.BudgetExpense
import com.jose.angel.hdz.rda.activeday.data.BudgetPeriod
import com.jose.angel.hdz.rda.activeday.data.BudgetRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BudgetUiState(
    val periodAmount: Double = 0.0,
    val currentPeriod: BudgetPeriod? = null,
    val currentExpenses: List<BudgetExpense> = emptyList(),
    val history: List<BudgetPeriod> = emptyList(),
) {
    val spent: Double get() = currentExpenses.sumOf { it.amount }
    val allocated: Double get() = periodAmount + (currentPeriod?.carryOverIn ?: 0.0)
    val remaining: Double get() = allocated - spent
}

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BudgetRepository = (application as ActiveDayApp).container.budgetRepository

    private val currentPeriodId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<BudgetUiState> = combine(
        repository.observeSettings(),
        repository.observePeriods(),
        currentPeriodId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeExpensesForPeriod(id)
        },
    ) { settings, periods, expenses ->
        val current = periods.firstOrNull { !it.closed }
        BudgetUiState(
            periodAmount = settings?.periodAmount ?: 0.0,
            currentPeriod = current,
            currentExpenses = expenses,
            history = periods.filter { it.closed },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BudgetUiState())

    init {
        refreshCurrentPeriod()
    }

    private fun refreshCurrentPeriod() {
        viewModelScope.launch {
            val period = repository.ensureCurrentPeriod()
            currentPeriodId.value = period.id
        }
    }

    fun setPeriodAmount(amount: Double) {
        viewModelScope.launch {
            repository.setPeriodAmount(amount)
        }
    }

    fun addExpense(amount: Double, note: String) {
        viewModelScope.launch {
            repository.addExpense(amount, note)
            refreshCurrentPeriod()
        }
    }

    fun deleteExpense(expense: BudgetExpense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            repository.resetAll()
            currentPeriodId.value = null
            refreshCurrentPeriod()
        }
    }
}
