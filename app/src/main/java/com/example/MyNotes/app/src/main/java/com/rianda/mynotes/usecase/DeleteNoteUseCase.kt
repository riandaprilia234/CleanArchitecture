package com.rianda.mynotes.usecase

import com.rianda.mynotes.data.NoteRepository
import com.rianda.mynotes.domain.DataCallback
import com.rianda.mynotes.domain.Note

class DeleteNoteUseCase(private val repository: NoteRepository) {

    fun execute(note: Note, callback: DataCallback<Boolean>? = null) {
        repository.deleteNote(note, callback)
    }
}