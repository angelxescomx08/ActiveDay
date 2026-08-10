package com.jose.angel.hdz.rda.activeday.ui.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jose.angel.hdz.rda.activeday.data.BudgetExpense
import com.jose.angel.hdz.rda.activeday.data.BudgetPeriod
import com.jose.angel.hdz.rda.activeday.ui.common.formatDate
import com.jose.angel.hdz.rda.activeday.ui.common.formatDateTime
import com.jose.angel.hdz.rda.activeday.ui.common.formatMoney

@Composable
fun BudgetScreen(
    modifier: Modifier = Modifier,
    viewModel: BudgetViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    var showAddExpense by remember { mutableStateOf(false) }
    var showEditAmount by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showAddExpense) {
        AddExpenseDialog(
            onConfirm = { amount, note ->
                viewModel.addExpense(amount, note)
                showAddExpense = false
            },
            onDismiss = { showAddExpense = false },
        )
    }
    if (showEditAmount) {
        EditAmountDialog(
            initialAmount = state.periodAmount,
            onConfirm = { amount ->
                viewModel.setPeriodAmount(amount)
                showEditAmount = false
            },
            onDismiss = { showEditAmount = false },
        )
    }
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Restablecer presupuesto") },
            text = { Text("Esto eliminará todos los periodos, gastos e historial de presupuesto. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAll()
                    showResetConfirm = false
                }) {
                    Text("Restablecer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancelar") }
            },
        )
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddExpense = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar gasto")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp, innerPadding.calculateTopPadding(), 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                BudgetSummaryCard(
                    state = state,
                    onEditAmount = { showEditAmount = true },
                )
            }
            item {
                Text("Gastos del periodo", style = MaterialTheme.typography.titleMedium)
            }
            if (state.currentExpenses.isEmpty()) {
                item {
                    Text(
                        "Aún no hay gastos registrados en este periodo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(state.currentExpenses, key = { it.id }) { expense ->
                    ExpenseRow(expense = expense, onDelete = { viewModel.deleteExpense(expense) })
                }
            }
            if (state.history.isNotEmpty()) {
                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("Historial", style = MaterialTheme.typography.titleMedium)
                }
                items(state.history, key = { it.id }) { period ->
                    HistoryRow(period = period)
                }
            }
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Restablecer todo", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun BudgetSummaryCard(state: BudgetUiState, onEditAmount: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            state.currentPeriod?.let { period ->
                Text(
                    "${formatDate(period.startMillis)} - ${formatDate(period.endMillisExclusive - 1)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                "Disponible: ${formatMoney(state.remaining)}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (state.remaining < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                "Presupuesto ${formatMoney(state.periodAmount)} + arrastre ${formatMoney(state.currentPeriod?.carryOverIn ?: 0.0)} " +
                    "− gastado ${formatMoney(state.spent)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Presupuesto por periodo: ${formatMoney(state.periodAmount)}")
                IconButton(onClick = onEditAmount) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar presupuesto")
                }
            }
        }
    }
}

@Composable
private fun ExpenseRow(expense: BudgetExpense, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(formatMoney(expense.amount), style = MaterialTheme.typography.titleMedium)
                if (expense.note.isNotBlank()) {
                    Text(expense.note, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    formatDateTime(expense.dateMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar gasto")
            }
        }
    }
}

@Composable
private fun HistoryRow(period: BudgetPeriod) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "${formatDate(period.startMillis)} - ${formatDate(period.endMillisExclusive - 1)}",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                "Presupuesto ${formatMoney(period.closingAllocated ?: 0.0)} − gastado ${formatMoney(period.closingSpent ?: 0.0)} " +
                    "= remanente ${formatMoney(period.closingCarryOverOut ?: 0.0)}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun AddExpenseDialog(
    onConfirm: (Double, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Nuevo gasto", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filterAmountInput() },
                    label = { Text("Monto") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota (opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    TextButton(onClick = {
                        val amount = amountText.toDoubleOrNull()
                        if (amount == null || amount <= 0) {
                            errorMessage = "Ingresa un monto válido mayor a 0"
                        } else {
                            onConfirm(amount, note.trim())
                        }
                    }) {
                        Text("Agregar")
                    }
                }
            }
        }
    }
}

@Composable
private fun EditAmountDialog(
    initialAmount: Double,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var amountText by remember { mutableStateOf(if (initialAmount == 0.0) "" else initialAmount.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Presupuesto por periodo", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Se renueva cada quincena (día 1 y día 16). Lo que no gastes se acumula; si gastas de más, se resta al siguiente.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filterAmountInput() },
                    label = { Text("Monto") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    TextButton(onClick = {
                        val amount = amountText.toDoubleOrNull()
                        if (amount == null || amount < 0) {
                            errorMessage = "Ingresa un monto válido"
                        } else {
                            onConfirm(amount)
                        }
                    }) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

private fun String.filterAmountInput(): String {
    var seenDot = false
    return filter { c ->
        when {
            c.isDigit() -> true
            c == '.' && !seenDot -> { seenDot = true; true }
            else -> false
        }
    }
}
