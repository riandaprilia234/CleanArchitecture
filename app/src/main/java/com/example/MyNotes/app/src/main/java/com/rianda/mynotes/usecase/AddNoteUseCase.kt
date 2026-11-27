package com.rianda.mynotes.usecase

import com.rianda.mynotes.data.NoteRepository
import com.rianda.mynotes.domain.DataCallback

class AddNoteUseCase(private val repository: NoteRepository) {

    fun execute(title: String, content: String, callback: DataCallback<Boolean>) {
        if (title.isBlank()) {
            callback.onError("Judul buku catatan tidak boleh kosong")
            return
        }
        repository.addNote(title, content, callback)
    }
}