package com.jose.angel.hdz.rda.activeday.ui.schedule

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jose.angel.hdz.rda.activeday.R
import com.jose.angel.hdz.rda.activeday.data.DayFlag
import com.jose.angel.hdz.rda.activeday.data.ExerciseSchedule

@Composable
fun ScheduleListScreen(
    schedules: List<ExerciseSchedule>,
    onAdd: () -> Unit,
    onEdit: (ExerciseSchedule) -> Unit,
    onDelete: (ExerciseSchedule) -> Unit,
    onToggleEnabled: (ExerciseSchedule, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add_schedule))
            }
        },
    ) { innerPadding ->
        if (schedules.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.schedule_list_empty))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, innerPadding.calculateTopPadding(), 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(schedules, key = { it.id }) { schedule ->
                    ScheduleCard(
                        schedule = schedule,
                        onClick = { onEdit(schedule) },
                        onDelete = { onDelete(schedule) },
                        onToggleEnabled = { enabled -> onToggleEnabled(schedule, enabled) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleCard(
    schedule: ExerciseSchedule,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = schedule.label.ifBlank { "${formatMinuteOfDay(schedule.startMinute)} - ${formatMinuteOfDay(schedule.endMinute)}" },
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = schedule.enabled, onCheckedChange = onToggleEnabled)
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete_schedule))
                    }
                }
            }
            Row(modifier = Modifier.padding(top = 8.dp)) {
                DayFlag.ORDERED.forEach { flag ->
                    DayDot(label = dayLabel(flag), active = schedule.hasDay(flag))
                }
            }
            Text(
                text = "${formatMinuteOfDay(schedule.startMinute)} - ${formatMinuteOfDay(schedule.endMinute)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = stringResource(
                    R.string.schedule_summary,
                    schedule.exerciseDurationMinutes,
                    schedule.workIntervalMinutes,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DayDot(label: String, active: Boolean) {
    Box(
        modifier = Modifier
            .padding(end = 6.dp)
            .size(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        )
    }
}
