package com.jose.angel.hdz.rda.activeday.ui.schedule

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jose.angel.hdz.rda.activeday.ActiveDayApp
import com.jose.angel.hdz.rda.activeday.alarm.AlarmScheduler
import com.jose.angel.hdz.rda.activeday.data.ExerciseSchedule
import com.jose.angel.hdz.rda.activeday.data.ScheduleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScheduleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ScheduleRepository = (application as ActiveDayApp).container.repository

    val schedules: StateFlow<List<ExerciseSchedule>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(schedule: ExerciseSchedule) {
        viewModelScope.launch {
            val id = repository.save(schedule)
            val saved = if (schedule.id == 0L) schedule.copy(id = id) else schedule
            Log.i("ActiveDay", "ViewModel.save id=${saved.id} enabled=${saved.enabled} days=${saved.daysMask} " +
                "start=${saved.startMinute} end=${saved.endMinute} work=${saved.workIntervalMinutes} " +
                "exercise=${saved.exerciseDurationMinutes}")
            AlarmScheduler.scheduleWindowStart(getApplication(), saved)
        }
    }

    fun delete(schedule: ExerciseSchedule) {
        viewModelScope.launch {
            AlarmScheduler.cancel(getApplication(), schedule.id)
            repository.delete(schedule)
        }
    }

    fun setEnabled(schedule: ExerciseSchedule, enabled: Boolean) {
        save(schedule.copy(enabled = enabled))
    }
}
