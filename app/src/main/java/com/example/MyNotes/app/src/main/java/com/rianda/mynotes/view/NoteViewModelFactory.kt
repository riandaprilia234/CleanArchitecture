package com.rianda.mynotes.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.rianda.mynotes.usecase.AddNoteUseCase
import com.rianda.mynotes.usecase.DeleteNoteUseCase
import com.rianda.mynotes.usecase.GetNotesUseCase
import com.rianda.mynotes.usecase.UpdateNoteUseCase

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