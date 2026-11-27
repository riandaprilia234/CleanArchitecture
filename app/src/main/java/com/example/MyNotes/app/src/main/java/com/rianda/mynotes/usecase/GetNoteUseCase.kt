package com.rianda.mynotes.usecase

import com.rianda.mynotes.data.NoteRepository
import com.rianda.mynotes.domain.DataCallback
import com.rianda.mynotes.domain.Note

class GetNotesUseCase(private val repository: NoteRepository) {

    fun execute(callback: DataCallback<List<Note>>) {
        repository.getAllNotes(callback)
    }
}
