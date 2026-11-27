package com.rianda.mynotes.usecase

import com.rianda.mynotes.data.NoteRepository
import com.rianda.mynotes.domain.DataCallback
import com.rianda.mynotes.domain.Note

class UpdateNoteUseCase(private val repository: NoteRepository) {

    fun execute(note: Note, callback: DataCallback<Boolean>? = null) {
        if (note.title.isBlank()) {
            callback?.onError("Judul buku catatan tidak boleh kosong")
            return
        }
        repository.updateNote(note, callback)
    }
}