package com.example.MyNotes.usecase

import com.example.MyNotes.data.NoteRepository
import com.example.MyNotes.domain.DataCallback

/**
 * UseCase: Menambahkan catatan baru
 * Sesuai dengan UML Diagram:
 * + AddNoteUseCase(repository : NoteRepository)
 * + execute(title : String, content : String, callback : DataCallback<Boolean>) : void
 */
class AddNoteUseCase(private val repository: NoteRepository) {

    fun execute(title: String, content: String, callback: DataCallback<Boolean>) {
        if (title.isBlank()) {
            callback.onError("Judul buku catatan tidak boleh kosong")
            return
        }
        repository.addNote(title, content, callback)
    }
}
