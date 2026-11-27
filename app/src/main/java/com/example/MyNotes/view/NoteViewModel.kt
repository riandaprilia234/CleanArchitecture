package com.example.MyNotes.view

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.MyNotes.domain.DataCallback
import com.example.MyNotes.domain.Note
import com.example.MyNotes.usecase.AddNoteUseCase
import com.example.MyNotes.usecase.DeleteNoteUseCase
import com.example.MyNotes.usecase.GetNotesUseCase
import com.example.MyNotes.usecase.UpdateNoteUseCase

/**
 * ViewModel untuk menghubungkan UI dengan UseCase
 * Sesuai dengan UML Diagram:
 * + NoteViewModel(addNoteUseCase : AddNoteUseCase, getNotesUseCase : GetNotesUseCase)
 * + getNotesLiveData() : LiveData<List<Note>>
 * + getMessageLiveData() : LiveData<String>
 * + fetchNotes() : void
 * + addNote(title : String, content : String) : void
 */
class NoteViewModel(
    private val addNoteUseCase: AddNoteUseCase,
    private val getNotesUseCase: GetNotesUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase? = null,
    private val deleteNoteUseCase: DeleteNoteUseCase? = null
) : ViewModel() {

    private val _notesLiveData = MutableLiveData<List<Note>>()
    val notesLiveData: LiveData<List<Note>> get() = _notesLiveData
    fun getNotesLiveData(): LiveData<List<Note>> = _notesLiveData

    private val _messageLiveData = MutableLiveData<String>()
    val messageLiveData: LiveData<String> get() = _messageLiveData
    fun getMessageLiveData(): LiveData<String> = _messageLiveData

    fun fetchNotes() {
        getNotesUseCase.execute(object : DataCallback<List<Note>> {
            override fun onSuccess(data: List<Note>) {
                _notesLiveData.postValue(data)
            }

            override fun onError(message: String) {
                _messageLiveData.postValue(message)
            }
        })
    }

    fun addNote(title: String, content: String) {
        addNoteUseCase.execute(title, content, object : DataCallback<Boolean> {
            override fun onSuccess(data: Boolean) {
                _messageLiveData.postValue("Catatan berhasil disimpan")
                fetchNotes()
            }

            override fun onError(message: String) {
                _messageLiveData.postValue(message)
            }
        })
    }

    fun updateNote(note: Note) {
        updateNoteUseCase?.execute(note, object : DataCallback<Boolean> {
            override fun onSuccess(data: Boolean) {
                _messageLiveData.postValue("Catatan berhasil diperbarui")
                fetchNotes()
            }

            override fun onError(message: String) {
                _messageLiveData.postValue(message)
            }
        })
    }

    fun deleteNote(note: Note) {
        deleteNoteUseCase?.execute(note, object : DataCallback<Boolean> {
            override fun onSuccess(data: Boolean) {
                _messageLiveData.postValue("Catatan berhasil dihapus")
                fetchNotes()
            }

            override fun onError(message: String) {
                _messageLiveData.postValue(message)
            }
        })
    }
}
