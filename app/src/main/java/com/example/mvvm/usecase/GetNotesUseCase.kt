package com.example.mvvm.usecase

import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.example.mvvm.data.NoteRepository
import com.example.mvvm.data.toDomain
import com.example.mvvm.domain.Note

/**
 * Use case: Get all notes as a LiveData list.
 */
class GetNotesUseCase(private val repository: NoteRepository) {
    operator fun invoke(): LiveData<List<Note>> {
        return repository.allNotes.map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
