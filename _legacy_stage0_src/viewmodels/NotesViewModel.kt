package com.musalia.vendie.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.musalia.vendie.models.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NotesViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private var database: DatabaseReference? = null

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes

    init {
        auth.addAuthStateListener { auth ->
            val userId = auth.currentUser?.uid
            if (userId != null) {
                database = FirebaseDatabase.getInstance().getReference("notes").child(userId)
                listenForNotes()

                // 🔹 Add mock data (only for testing)
                addMockNotes()
            } else {
                println("🔥 No user is signed in.")
            }
        }
    }

    private fun listenForNotes() {
        database?.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val noteList = mutableListOf<Note>()
                for (noteSnapshot in snapshot.children) {
                    val note = noteSnapshot.getValue(Note::class.java)
                    if (note != null) noteList.add(note)
                }
                _notes.value = noteList
            }

            override fun onCancelled(error: DatabaseError) {
                println("🔥 Error loading notes: ${error.message}")
            }
        })
    }

    fun addNote(note: Note) {
        val newRef = database?.push()
        val noteWithId = note.copy(id = newRef?.key ?: "")
        newRef?.setValue(noteWithId) { error, _ ->
            if (error != null) {
                println("🔥 Error adding note: ${error.message}")
            } else {
                println("✅ Note added: ${noteWithId.title}")
            }
        }
    }

    fun updateNote(note: Note) {
        if (note.id.isNotEmpty()) {
            database?.child(note.id)?.setValue(note) { error, _ ->
                if (error != null) {
                    println("🔥 Error updating note: ${error.message}")
                } else {
                    println("✅ Note updated: ${note.title}")
                }
            }
        }
    }

    fun deleteNote(noteId: String) {
        if (noteId.isNotEmpty()) {
            database?.child(noteId)?.removeValue { error, _ ->
                if (error != null) {
                    println("🔥 Error deleting note: ${error.message}")
                } else {
                    println("✅ Note deleted: $noteId")
                }
            }
        }
    }

    private fun addMockNotes() {
        val mockNotes = listOf(
            Note(title = "Market Strategy", content = "Expand into new neighborhoods."),
            Note(title = "Supplies Checklist", content = "Tomatoes, onions, cooking oil."),
            Note(title = "Customer Feedback", content = "Add more spicy options."),
            Note(title = "To-Do Today", content = "Restock gas, call supplier."),
            Note(title = "Promotion Plan", content = "Free soda with every meal."),
            Note(title = "Sales Target", content = "Reach 50 meals/day."),
            Note(title = "Menu Ideas", content = "Try grilled plantain wrap."),
            Note(title = "Vendor Meetup", content = "Saturday 2 PM at city hall."),
            Note(title = "Expense Tracker", content = "Track fuel and ingredient costs."),
            Note(title = "New Recipe", content = "Jollof rice with chicken.")
        )

        mockNotes.forEach { note ->
            addNote(note)
        }
    }

    companion object {
        val Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotesViewModel() as T
            }
        }
    }
}
