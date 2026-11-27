package com.example.MyNotes.usecase

import com.example.MyNotes.data.NoteRepository
import com.example.MyNotes.domain.DataCallback
import com.example.MyNotes.domain.Note

/**
 * UseCase: Menghapus catatan
 */
class DeleteNoteUseCase(private val repository: NoteRepository) {

    fun execute(note: Note, callback: DataCallback<Boolean>? = null) {
        repository.deleteNote(note, callback)
    }
}
