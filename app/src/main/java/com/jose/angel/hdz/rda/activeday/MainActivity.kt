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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jose.angel.hdz.rda.activeday.data.ExerciseSchedule
import com.jose.angel.hdz.rda.activeday.ui.schedule.ScheduleEditScreen
import com.jose.angel.hdz.rda.activeday.ui.schedule.ScheduleListScreen
import com.jose.angel.hdz.rda.activeday.ui.schedule.ScheduleViewModel
import com.jose.angel.hdz.rda.activeday.ui.theme.ActiveDayTheme

private sealed interface Screen {
    data object List : Screen
    data class Edit(val schedule: ExerciseSchedule?) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActiveDayTheme {
                var screen by remember { mutableStateOf<Screen>(Screen.List) }
                val viewModel: ScheduleViewModel = viewModel()
                val schedules by viewModel.schedules.collectAsState()

                RequestRuntimePermissions()

                when (val current = screen) {
                    is Screen.List -> ScheduleListScreen(
                        schedules = schedules,
                        onAdd = { screen = Screen.Edit(null) },
                        onEdit = { schedule -> screen = Screen.Edit(schedule) },
                        onDelete = { schedule -> viewModel.delete(schedule) },
                        onToggleEnabled = { schedule, enabled -> viewModel.setEnabled(schedule, enabled) },
                        modifier = Modifier.fillMaxSize(),
                    )
                    is Screen.Edit -> ScheduleEditScreen(
                        initial = current.schedule,
                        onSave = { schedule ->
                            viewModel.save(schedule)
                            screen = Screen.List
                        },
                        onCancel = { screen = Screen.List },
                        modifier = Modifier.fillMaxSize(),
                    )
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
