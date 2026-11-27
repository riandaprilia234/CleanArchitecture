package com.example.mvvm.view

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mvvm.data.AppDatabase
import com.example.mvvm.data.NoteAdapter
import com.example.mvvm.data.NoteRepository
import com.example.mvvm.databinding.ActivityMainBinding
import com.example.mvvm.usecase.AddNoteUseCase
import com.example.mvvm.usecase.DeleteNoteUseCase
import com.example.mvvm.usecase.GetNotesUseCase
import com.example.mvvm.usecase.UpdateNoteUseCase

/**
 * Main screen: displays the list of all saved notes.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        setupRecyclerView()
        observeNotes()

        // FAB: open NoteActivity to add a new note
        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(this, NoteActivity::class.java))
        }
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

    private fun setupRecyclerView() {
        adapter = NoteAdapter(
            onNoteClick = { note ->
                // Open NoteActivity for editing
                val intent = Intent(this, NoteActivity::class.java).apply {
                    putExtra(NoteActivity.EXTRA_NOTE_ID, note.id)
                    putExtra(NoteActivity.EXTRA_NOTE_TITLE, note.title)
                    putExtra(NoteActivity.EXTRA_NOTE_CONTENT, note.content)
                    putExtra(NoteActivity.EXTRA_NOTE_TIMESTAMP, note.timestamp)
                }
                startActivity(intent)
            },
            onDeleteClick = { note ->
                viewModel.deleteNote(note)
            }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter
    }

    private fun observeNotes() {
        viewModel.allNotes.observe(this) { notes ->
            adapter.submitList(notes)
            binding.tvEmptyState.visibility =
                if (notes.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}
