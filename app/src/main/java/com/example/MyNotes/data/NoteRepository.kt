package com.example.MyNotes.data

import com.example.MyNotes.domain.DataCallback
import com.example.MyNotes.domain.Note
import java.util.concurrent.Executors

/**
 * Repository yang mengelola akses data catatan
 * Menggunakan background executor untuk operasi Room secara async
 */
class NoteRepository(private val noteDao: NoteDao) {

    private val executor = Executors.newSingleThreadExecutor()

    fun getAllNotes(callback: DataCallback<List<Note>>) {
        executor.execute {
            try {
                val entities = noteDao.getAllNotesList()
                val notes = entities.map { it.toDomain() }
                callback.onSuccess(notes)
            } catch (e: Exception) {
                callback.onError(e.message ?: "Gagal mengambil catatan")
            }
        }
    }

    fun addNote(title: String, content: String, callback: DataCallback<Boolean>) {
        executor.execute {
            try {
                val entity = NoteEntity(title = title, content = content)
                noteDao.insertNote(entity)
                callback.onSuccess(true)
            } catch (e: Exception) {
                callback.onError(e.message ?: "Gagal menambahkan catatan")
            }
        }
    }

    fun updateNote(note: Note, callback: DataCallback<Boolean>? = null) {
        executor.execute {
            try {
                noteDao.updateNote(note.toEntity())
                callback?.onSuccess(true)
            } catch (e: Exception) {
                callback?.onError(e.message ?: "Gagal memperbarui catatan")
            }
        }
    }

    fun deleteNote(note: Note, callback: DataCallback<Boolean>? = null) {
        executor.execute {
            try {
                noteDao.deleteNote(note.toEntity())
                callback?.onSuccess(true)
            } catch (e: Exception) {
                callback?.onError(e.message ?: "Gagal menghapus catatan")
            }
        }
    }

    private fun Note.toEntity(): NoteEntity = NoteEntity(
        id = id,
        title = title,
        content = content,
        timestamp = timestamp
    )
}

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    title = title,
    content = content,
    timestamp = timestamp
)
