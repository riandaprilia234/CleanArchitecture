package com.example.mvvm.view

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mvvm.domain.Note
import com.example.mvvm.usecase.AddNoteUseCase
import com.example.mvvm.usecase.DeleteNoteUseCase
import com.example.mvvm.usecase.GetNotesUseCase
import com.example.mvvm.usecase.UpdateNoteUseCase
import kotlinx.coroutines.launch

/**
 * ViewModel that exposes note operations to the UI layer.
 */
class NoteViewModel(
    private val getNotesUseCase: GetNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    /** LiveData list of all notes observed by the UI. */
    val allNotes: LiveData<List<Note>> = getNotesUseCase()

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            val note = Note(title = title, content = content)
            addNoteUseCase(note)
        }
    }

    fun updateNote(note: Note, newTitle: String, newContent: String) {
        viewModelScope.launch {
            val updated = note.copy(title = newTitle, content = newContent)
            updateNoteUseCase(updated)
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            deleteNoteUseCase(note)
        }
    }
}
