package com.jose.angel.hdz.rda.activeday.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM exercise_schedules ORDER BY startMinute ASC")
    fun getAll(): Flow<List<ExerciseSchedule>>

    @Query("SELECT * FROM exercise_schedules WHERE enabled = 1")
    suspend fun getAllEnabled(): List<ExerciseSchedule>

    @Query("SELECT * FROM exercise_schedules WHERE id = :id")
    suspend fun getById(id: Long): ExerciseSchedule?

    @Upsert
    suspend fun upsert(schedule: ExerciseSchedule): Long

    @Delete
    suspend fun delete(schedule: ExerciseSchedule)
}
