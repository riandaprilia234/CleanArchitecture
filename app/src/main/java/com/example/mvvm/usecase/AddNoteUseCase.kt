package com.example.mvvm.usecase

import com.example.mvvm.data.NoteRepository
import com.example.mvvm.domain.DataCallback

class AddNoteUseCase(private val repository: NoteRepository) {

    fun execute(title: String, content: String, callback: DataCallback<Boolean>) {
        if (title.isBlank()) {
            callback.onError("Judul buku catatan tidak boleh kosong")
            return
        }
        repository.addNote(title, content, callback)
    }
}
