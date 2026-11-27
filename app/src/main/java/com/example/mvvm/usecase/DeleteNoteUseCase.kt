package com.example.mvvm.usecase

import com.example.mvvm.data.NoteRepository
import com.example.mvvm.domain.Note

/**
 * Use case: Delete an existing note from the repository.
 */
class DeleteNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(note: Note) {
        repository.deleteNote(note)
    }
}
