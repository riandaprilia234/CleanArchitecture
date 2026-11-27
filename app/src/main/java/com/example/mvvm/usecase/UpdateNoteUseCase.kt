package com.example.mvvm.usecase

import com.example.mvvm.data.NoteRepository
import com.example.mvvm.domain.Note

/**
 * Use case: Update an existing note in the repository.
 */
class UpdateNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(note: Note) {
        require(note.title.isNotBlank()) { "Judul catatan tidak boleh kosong" }
        repository.updateNote(note)
    }
}
