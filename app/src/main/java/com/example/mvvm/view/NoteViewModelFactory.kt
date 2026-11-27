package com.example.mvvm.view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mvvm.usecase.AddNoteUseCase
import com.example.mvvm.usecase.DeleteNoteUseCase
import com.example.mvvm.usecase.GetNotesUseCase
import com.example.mvvm.usecase.UpdateNoteUseCase

/**
 * Factory to instantiate NoteViewModel with its use case dependencies.
 */
class NoteViewModelFactory(
    private val getNotesUseCase: GetNotesUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
            return NoteViewModel(
                getNotesUseCase,
                addNoteUseCase,
                updateNoteUseCase,
                deleteNoteUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
