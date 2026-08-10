package com.jose.angel.hdz.rda.activeday.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val dao: NoteDao) {
    fun observeAll(): Flow<List<Note>> = dao.getAll()

    suspend fun save(note: Note): Long = dao.upsert(note)

    suspend fun delete(note: Note) = dao.delete(note)
}
