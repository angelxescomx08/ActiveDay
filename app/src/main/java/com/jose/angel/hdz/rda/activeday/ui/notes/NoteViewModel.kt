package com.jose.angel.hdz.rda.activeday.ui.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jose.angel.hdz.rda.activeday.ActiveDayApp
import com.jose.angel.hdz.rda.activeday.data.Note
import com.jose.angel.hdz.rda.activeday.data.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: NoteRepository = (application as ActiveDayApp).container.noteRepository

    val notes: StateFlow<List<Note>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(note: Note) {
        viewModelScope.launch {
            val toSave = if (note.id == 0L) note.copy(dateMillis = System.currentTimeMillis()) else note
            repository.save(toSave)
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }
}
