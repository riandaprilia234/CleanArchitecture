package com.example.mvvm.view

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.mvvm.data.AppDatabase
import com.example.mvvm.data.NoteRepository
import com.example.mvvm.databinding.ActivityNoteBinding
import com.example.mvvm.domain.Note
import com.example.mvvm.usecase.AddNoteUseCase
import com.example.mvvm.usecase.DeleteNoteUseCase
import com.example.mvvm.usecase.GetNotesUseCase
import com.example.mvvm.usecase.UpdateNoteUseCase

/**
 * Screen for adding a new note or editing an existing one.
 */
class NoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoteBinding
    private lateinit var viewModel: NoteViewModel

    /** The note being edited, null when adding a new note. */
    private var existingNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        loadIntentData()
        setupButtons()
    }

    private fun setupViewModel() {
        val dao = AppDatabase.getDatabase(this).noteDao()
        val repository = NoteRepository(dao)
        val factory = NoteViewModelFactory(
            GetNotesUseCase(repository),
            AddNoteUseCase(repository),
            UpdateNoteUseCase(repository),
            DeleteNoteUseCase(repository)
        )
        viewModel = ViewModelProvider(this, factory)[NoteViewModel::class.java]
    }

    private fun loadIntentData() {
        val noteId = intent.getIntExtra(EXTRA_NOTE_ID, -1)
        if (noteId != -1) {
            // Editing mode
            existingNote = Note(
                id = noteId,
                title = intent.getStringExtra(EXTRA_NOTE_TITLE) ?: "",
                content = intent.getStringExtra(EXTRA_NOTE_CONTENT) ?: "",
                timestamp = intent.getLongExtra(EXTRA_NOTE_TIMESTAMP, System.currentTimeMillis())
            )
            binding.etNoteTitle.setText(existingNote!!.title)
            binding.etNoteContent.setText(existingNote!!.content)
            binding.btnSave.text = "Perbarui Catatan"
            supportActionBar?.title = "Edit Catatan"
        } else {
            supportActionBar?.title = "Catatan Baru"
        }
    }

    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            val title = binding.etNoteTitle.text.toString().trim()
            val content = binding.etNoteContent.text.toString().trim()

            if (title.isEmpty()) {
                binding.etNoteTitle.error = "Judul tidak boleh kosong"
                binding.etNoteTitle.requestFocus()
                return@setOnClickListener
            }

            val note = existingNote
            if (note == null) {
                viewModel.addNote(title, content)
                Toast.makeText(this, "Catatan disimpan!", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.updateNote(note, title, content)
                Toast.makeText(this, "Catatan diperbarui!", Toast.LENGTH_SHORT).show()
            }
            finish()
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
