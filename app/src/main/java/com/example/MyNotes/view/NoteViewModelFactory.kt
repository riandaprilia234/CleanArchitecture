package com.example.MyNotes.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.MyNotes.usecase.AddNoteUseCase
import com.example.MyNotes.usecase.DeleteNoteUseCase
import com.example.MyNotes.usecase.GetNotesUseCase
import com.example.MyNotes.usecase.UpdateNoteUseCase

/**
 * Factory untuk NoteViewModel
 * Sesuai dengan UML Diagram:
 * + NoteViewModelFactory(addNoteUseCase : AddNoteUseCase, getNotesUseCase : GetNotesUseCase)
 * + create(modelClass : Class<T>) : T
 */
class NoteViewModelFactory(
    private val addNoteUseCase: AddNoteUseCase,
    private val getNotesUseCase: GetNotesUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase? = null,
    private val deleteNoteUseCase: DeleteNoteUseCase? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
            return NoteViewModel(
                addNoteUseCase,
                getNotesUseCase,
                updateNoteUseCase,
                deleteNoteUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
