package com.jose.angel.hdz.rda.activeday.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.jose.angel.hdz.rda.activeday.R
import com.jose.angel.hdz.rda.activeday.data.DayFlag
import com.jose.angel.hdz.rda.activeday.data.ExerciseSchedule

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleEditScreen(
    initial: ExerciseSchedule?,
    onSave: (ExerciseSchedule) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var label by rememberSaveable { mutableStateOf(initial?.label ?: "") }
    var daysMask by rememberSaveable { mutableStateOf(initial?.daysMask ?: 0) }
    var startMinute by rememberSaveable { mutableStateOf(initial?.startMinute ?: 8 * 60) }
    var endMinute by rememberSaveable { mutableStateOf(initial?.endMinute ?: 18 * 60) }
    var workIntervalText by rememberSaveable { mutableStateOf((initial?.workIntervalMinutes ?: 30).toString()) }
    var exerciseDurationText by rememberSaveable { mutableStateOf((initial?.exerciseDurationMinutes ?: 5).toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    if (showStartPicker) {
        TimePickerDialog(
            initialMinute = startMinute,
            onConfirm = { startMinute = it; showStartPicker = false },
            onDismiss = { showStartPicker = false },
        )
    }
    if (showEndPicker) {
        TimePickerDialog(
            initialMinute = endMinute,
            onConfirm = { endMinute = it; showEndPicker = false },
            onDismiss = { showEndPicker = false },
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (initial == null) R.string.edit_title_new else R.string.edit_title_edit)) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_cancel))
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text(stringResource(R.string.edit_label_name)) },
                modifier = Modifier.fillMaxWidth(),
            )

            Text(stringResource(R.string.edit_label_days), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DayFlag.ORDERED.forEach { flag ->
                    val selected = (daysMask and flag) != 0
                    FilterChip(
                        selected = selected,
                        onClick = {
                            daysMask = if (selected) daysMask and flag.inv() else daysMask or flag
                        },
                        label = { Text(dayLabel(flag)) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = { showStartPicker = true }, modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(stringResource(R.string.edit_start_time, formatMinuteOfDay(startMinute)))
                }
                OutlinedButton(onClick = { showEndPicker = true }, modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Text(stringResource(R.string.edit_end_time, formatMinuteOfDay(endMinute)))
                }
            }

            OutlinedTextField(
                value = workIntervalText,
                onValueChange = { workIntervalText = it.filter(Char::isDigit) },
                label = { Text(stringResource(R.string.edit_work_interval)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = exerciseDurationText,
                onValueChange = { exerciseDurationText = it.filter(Char::isDigit) },
                label = { Text(stringResource(R.string.edit_exercise_duration)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = {
                    val workInterval = workIntervalText.toIntOrNull()
                    val exerciseDuration = exerciseDurationText.toIntOrNull()
                    errorMessage = validate(daysMask, startMinute, endMinute, workInterval, exerciseDuration)
                    if (errorMessage == null) {
                        onSave(
                            ExerciseSchedule(
                                id = initial?.id ?: 0,
                                label = label,
                                daysMask = daysMask,
                                startMinute = startMinute,
                                endMinute = endMinute,
                                workIntervalMinutes = workInterval!!,
                                exerciseDurationMinutes = exerciseDuration!!,
                                enabled = initial?.enabled ?: true,
                            ),
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }
}

private fun validate(daysMask: Int, startMinute: Int, endMinute: Int, workInterval: Int?, exerciseDuration: Int?): String? = when {
    daysMask == 0 -> "Selecciona al menos un día"
    startMinute >= endMinute -> "La hora de fin debe ser posterior a la de inicio"
    workInterval == null || workInterval <= 0 -> "El intervalo de espera debe ser mayor a 0"
    exerciseDuration == null || exerciseDuration <= 0 -> "La duración del ejercicio debe ser mayor a 0"
    exerciseDuration >= workInterval -> "La duración del ejercicio debe ser menor al intervalo de espera"
    else -> null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialMinute: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = initialMinute / 60,
        initialMinute = initialMinute % 60,
        is24Hour = true,
    )
    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(modifier = Modifier.padding(16.dp)) {
                TimePicker(state = state)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                    TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                        Text(stringResource(R.string.action_ok))
                    }
                }
            }
        }
    }
}
