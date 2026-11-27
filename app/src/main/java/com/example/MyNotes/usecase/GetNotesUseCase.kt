package com.example.MyNotes.usecase

import com.example.MyNotes.data.NoteRepository
import com.example.MyNotes.domain.DataCallback
import com.example.MyNotes.domain.Note

/**
 * UseCase: Mengambil seluruh daftar catatan
 * Sesuai dengan UML Diagram:
 * + GetNotesUseCase(repository : NoteRepository)
 * + execute(callback : DataCallback<List<Note>>) : void
 */
class GetNotesUseCase(private val repository: NoteRepository) {

    fun execute(callback: DataCallback<List<Note>>) {
        repository.getAllNotes(callback)
    }
}
