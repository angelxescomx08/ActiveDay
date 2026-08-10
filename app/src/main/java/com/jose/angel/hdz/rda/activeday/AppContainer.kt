package com.jose.angel.hdz.rda.activeday

import android.content.Context
import com.jose.angel.hdz.rda.activeday.data.AppDatabase
import com.jose.angel.hdz.rda.activeday.data.BudgetRepository
import com.jose.angel.hdz.rda.activeday.data.NoteRepository
import com.jose.angel.hdz.rda.activeday.data.ScheduleRepository

class AppContainer(context: Context) {
    val repository: ScheduleRepository by lazy {
        ScheduleRepository(AppDatabase.getInstance(context).scheduleDao())
    }
    val budgetRepository: BudgetRepository by lazy {
        BudgetRepository(AppDatabase.getInstance(context).budgetDao())
    }
    val noteRepository: NoteRepository by lazy {
        NoteRepository(AppDatabase.getInstance(context).noteDao())
    }
}
