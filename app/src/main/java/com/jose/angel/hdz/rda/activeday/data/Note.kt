package com.jose.angel.hdz.rda.activeday.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String = "",
    /** System date/time this note was created, in millis since epoch. */
    val dateMillis: Long = 0,
)
