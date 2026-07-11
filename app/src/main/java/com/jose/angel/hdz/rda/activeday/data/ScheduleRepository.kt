package com.jose.angel.hdz.rda.activeday.data

import kotlinx.coroutines.flow.Flow

class ScheduleRepository(private val dao: ScheduleDao) {
    fun observeAll(): Flow<List<ExerciseSchedule>> = dao.getAll()

    suspend fun getAllEnabled(): List<ExerciseSchedule> = dao.getAllEnabled()

    suspend fun getById(id: Long): ExerciseSchedule? = dao.getById(id)

    suspend fun save(schedule: ExerciseSchedule): Long = dao.upsert(schedule)

    suspend fun delete(schedule: ExerciseSchedule) = dao.delete(schedule)
}
