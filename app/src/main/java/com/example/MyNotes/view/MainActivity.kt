package com.example.MyNotes.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.MyNotes.data.AppDatabase
import com.example.MyNotes.data.NoteAdapter
import com.example.MyNotes.data.NoteRepository
import com.example.MyNotes.usecase.AddNoteUseCase
import com.example.MyNotes.usecase.DeleteNoteUseCase
import com.example.MyNotes.usecase.GetNotesUseCase
import com.example.MyNotes.usecase.UpdateNoteUseCase
import com.example.mvvm.databinding.ActivityMainBinding

/**
 * Tampilan Utama: BUKU CATATANKU
 * Sesuai dengan UML Diagram:
 * - viewModel: NoteViewModel
 * # onCreate(savedInstanceState: Bundle): void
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
        setupListeners()
        observeViewModel()

        viewModel.fetchNotes()
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchNotes()
    }

    private fun setupViewModel() {
        val dao = AppDatabase.getDatabase(this).noteDao()
        val repository = NoteRepository(dao)
        val addNoteUseCase = AddNoteUseCase(repository)
        val getNotesUseCase = GetNotesUseCase(repository)
        val updateNoteUseCase = UpdateNoteUseCase(repository)
        val deleteNoteUseCase = DeleteNoteUseCase(repository)

        val factory = NoteViewModelFactory(
            addNoteUseCase,
            getNotesUseCase,
            updateNoteUseCase,
            deleteNoteUseCase
        )
        viewModel = ViewModelProvider(this, factory)[NoteViewModel::class.java]
    }

    private fun setupRecyclerView() {
        adapter = NoteAdapter(
            onNoteClick = { note ->
                // Buka NoteActivity untuk mengedit catatan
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

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etContent.text.toString().trim()

            if (title.isEmpty()) {
                binding.etTitle.error = "Judul buku catatan tidak boleh kosong"
                binding.etTitle.requestFocus()
                return@setOnClickListener
            }

            viewModel.addNote(title, content)

            // Bersihkan input field setelah disimpan
            binding.etTitle.text?.clear()
            binding.etContent.text?.clear()
            binding.etTitle.clearFocus()
            binding.etContent.clearFocus()
        }
    }

    private fun observeViewModel() {
        viewModel.getNotesLiveData().observe(this) { notes ->
            adapter.submitList(notes)
            binding.tvEmptyState.visibility = if (notes.isNullOrEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.getMessageLiveData().observe(this) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
