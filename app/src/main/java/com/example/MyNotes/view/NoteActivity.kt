package com.example.MyNotes.view

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.MyNotes.data.AppDatabase
import com.example.MyNotes.data.NoteRepository
import com.example.MyNotes.domain.Note
import com.example.MyNotes.usecase.AddNoteUseCase
import com.example.MyNotes.usecase.DeleteNoteUseCase
import com.example.MyNotes.usecase.GetNotesUseCase
import com.example.MyNotes.usecase.UpdateNoteUseCase
import com.example.mvvm.databinding.ActivityNoteBinding

/**
 * Layar untuk melihat / mengedit catatan tersimpan
 */
class NoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteBinding
    private lateinit var viewModel: NoteViewModel
    private var noteId: Int = -1
    private var noteTimestamp: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        loadIntentData()
        setupListeners()
    }

    private fun setupViewModel() {
        val dao = AppDatabase.getDatabase(this).noteDao()
        val repository = NoteRepository(dao)
        val factory = NoteViewModelFactory(
            AddNoteUseCase(repository),
            GetNotesUseCase(repository),
            UpdateNoteUseCase(repository),
            DeleteNoteUseCase(repository)
        )
        viewModel = ViewModelProvider(this, factory)[NoteViewModel::class.java]

        viewModel.getMessageLiveData().observe(this) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun loadIntentData() {
        noteId = intent.getIntExtra(EXTRA_NOTE_ID, -1)
        val title = intent.getStringExtra(EXTRA_NOTE_TITLE) ?: ""
        val content = intent.getStringExtra(EXTRA_NOTE_CONTENT) ?: ""
        noteTimestamp = intent.getLongExtra(EXTRA_NOTE_TIMESTAMP, System.currentTimeMillis())

        if (noteId != -1) {
            binding.etNoteTitle.setText(title)
            binding.etNoteContent.setText(content)
            binding.btnSave.text = "Perbarui Catatan"
        }
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val title = binding.etNoteTitle.text.toString().trim()
            val content = binding.etNoteContent.text.toString().trim()

            if (title.isEmpty()) {
                binding.etNoteTitle.error = "Judul buku catatan tidak boleh kosong"
                binding.etNoteTitle.requestFocus()
                return@setOnClickListener
            }

            if (noteId != -1) {
                val updatedNote = Note(
                    id = noteId,
                    title = title,
                    content = content,
                    timestamp = System.currentTimeMillis()
                )
                viewModel.updateNote(updatedNote)
            } else {
                viewModel.addNote(title, content)
            }
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    companion object {
        const val EXTRA_NOTE_ID = "extra_note_id"
        const val EXTRA_NOTE_TITLE = "extra_note_title"
        const val EXTRA_NOTE_CONTENT = "extra_note_content"
        const val EXTRA_NOTE_TIMESTAMP = "extra_note_timestamp"
    }
}
