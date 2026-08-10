package com.jose.angel.hdz.rda.activeday

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jose.angel.hdz.rda.activeday.data.ExerciseSchedule
import com.jose.angel.hdz.rda.activeday.data.Note
import com.jose.angel.hdz.rda.activeday.ui.budget.BudgetScreen
import com.jose.angel.hdz.rda.activeday.ui.notes.NoteEditScreen
import com.jose.angel.hdz.rda.activeday.ui.notes.NoteViewModel
import com.jose.angel.hdz.rda.activeday.ui.notes.NotesListScreen
import com.jose.angel.hdz.rda.activeday.ui.schedule.ScheduleEditScreen
import com.jose.angel.hdz.rda.activeday.ui.schedule.ScheduleListScreen
import com.jose.angel.hdz.rda.activeday.ui.schedule.ScheduleViewModel
import com.jose.angel.hdz.rda.activeday.ui.theme.ActiveDayTheme

private sealed interface ScheduleScreen {
    data object List : ScheduleScreen
    data class Edit(val schedule: ExerciseSchedule?) : ScheduleScreen
}

private sealed interface NotesScreen {
    data object List : NotesScreen
    data class Edit(val note: Note?) : NotesScreen
}

private val TAB_TITLES = listOf("Días activos", "Presupuestos", "Notas")

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveDayTheme {
                var selectedTab by rememberSaveable { mutableStateOf(0) }
                var scheduleScreen by remember { mutableStateOf<ScheduleScreen>(ScheduleScreen.List) }
                var notesScreen by remember { mutableStateOf<NotesScreen>(NotesScreen.List) }

                val scheduleViewModel: ScheduleViewModel = viewModel()
                val schedules by scheduleViewModel.schedules.collectAsState()
                val noteViewModel: NoteViewModel = viewModel()
                val notes by noteViewModel.notes.collectAsState()

                RequestRuntimePermissions()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        PrimaryTabRow(
                            selectedTabIndex = selectedTab,
                            modifier = Modifier.statusBarsPadding(),
                        ) {
                            TAB_TITLES.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title) },
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    when (selectedTab) {
                        0 -> when (val current = scheduleScreen) {
                            is ScheduleScreen.List -> ScheduleListScreen(
                                schedules = schedules,
                                onAdd = { scheduleScreen = ScheduleScreen.Edit(null) },
                                onEdit = { schedule -> scheduleScreen = ScheduleScreen.Edit(schedule) },
                                onDelete = { schedule -> scheduleViewModel.delete(schedule) },
                                onToggleEnabled = { schedule, enabled -> scheduleViewModel.setEnabled(schedule, enabled) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            )
                            is ScheduleScreen.Edit -> ScheduleEditScreen(
                                initial = current.schedule,
                                onSave = { schedule ->
                                    scheduleViewModel.save(schedule)
                                    scheduleScreen = ScheduleScreen.List
                                },
                                onCancel = { scheduleScreen = ScheduleScreen.List },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            )
                        }
                        1 -> BudgetScreen(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        )
                        2 -> when (val current = notesScreen) {
                            is NotesScreen.List -> NotesListScreen(
                                notes = notes,
                                onAdd = { notesScreen = NotesScreen.Edit(null) },
                                onEdit = { note -> notesScreen = NotesScreen.Edit(note) },
                                onDelete = { note -> noteViewModel.delete(note) },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            )
                            is NotesScreen.Edit -> NoteEditScreen(
                                initial = current.note,
                                onSave = { note ->
                                    noteViewModel.save(note)
                                    notesScreen = NotesScreen.List
                                },
                                onCancel = { notesScreen = NotesScreen.List },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RequestRuntimePermissions() {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                context.startActivity(intent)
            }
        }
    }
}
