package com.example.MyNotes.usecase

import com.example.MyNotes.data.NoteRepository
import com.example.MyNotes.domain.DataCallback
import com.example.MyNotes.domain.Note

/**
 * UseCase: Memperbarui catatan
 */
class UpdateNoteUseCase(private val repository: NoteRepository) {

    fun execute(note: Note, callback: DataCallback<Boolean>? = null) {
        if (note.title.isBlank()) {
            callback?.onError("Judul buku catatan tidak boleh kosong")
            return
        }
        repository.updateNote(note, callback)
    }
}
