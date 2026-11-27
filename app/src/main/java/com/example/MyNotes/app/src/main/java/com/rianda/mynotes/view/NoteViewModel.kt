package com.rianda.mynotes.view

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.rianda.mynotes.domain.DataCallback
import com.rianda.mynotes.domain.Note
import com.rianda.mynotes.usecase.AddNoteUseCase
import com.rianda.mynotes.usecase.DeleteNoteUseCase
import com.rianda.mynotes.usecase.GetNotesUseCase
import com.rianda.mynotes.usecase.UpdateNoteUseCase

class NoteViewModel(
    private val addNoteUseCase: AddNoteUseCase,
    private val getNotesUseCase: GetNotesUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase? = null,
    private val deleteNoteUseCase: DeleteNoteUseCase? = null
) : ViewModel() {

    private val _notesLiveData = MutableLiveData<List<Note>>()
    private val _messageLiveData = MutableLiveData<String>()

    fun getNotesLiveData(): LiveData<List<Note>> = _notesLiveData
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