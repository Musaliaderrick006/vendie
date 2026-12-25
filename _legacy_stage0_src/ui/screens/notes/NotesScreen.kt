package com.musalia.vendie.ui.screens.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.musalia.vendie.models.Note
import com.musalia.vendie.viewmodels.NotesViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(navController: NavController) {
    val notesViewModel: NotesViewModel = viewModel(factory = NotesViewModel.Factory)
    // Use collectAsStateWithLifecycle for better lifecycle awareness
    val notes by notesViewModel.notes.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var currentNote by remember { mutableStateOf(Note()) }
    var isEditing by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notes & Reminders", fontSize = 20.sp) },
                actions = {
                    IconButton(onClick = {
                        currentNote = Note() // Clear current note
                        isEditing = false // Set as not editing
                        showDialog = true // Show the dialog to add new note
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Note", tint = colors.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.surfaceVariant)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    currentNote = Note()
                    isEditing = false
                    showDialog = true
                },
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            ) {
                Icon(Icons.Default.Add, "Add new note")
            }
        },
        content = { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 8.dp), // Adjusted padding
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (notes.isEmpty()) {
                    item {
                        Text(
                            text = "No notes yet. Click the '+' to add one.",
                            color = colors.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(16.dp) // Added padding for better visual
                        )
                    }
                } else {
                    items(notes, key = { it.id }) { note -> // Added key for better item updates
                        NoteItem(
                            note = note,
                            onEdit = {
                                currentNote = it.copy()
                                isEditing = true
                                showDialog = true
                            },
                            onDelete = { noteId ->
                                scope.launch {
                                    notesViewModel.deleteNote(noteId)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(), // Ensure NoteItem takes full width
                            cardShape = RoundedCornerShape(12.dp),
                            titleColor = colors.onSurface,
                            contentColor = colors.onSurface.copy(alpha = 0.8f),
                            iconColor = colors.primary,
                            deleteIconColor = colors.error
                        )
                    }
                }
            }

            if (showDialog) {
                AddEditNoteDialog(
                    note = currentNote,
                    isEditing = isEditing,
                    onNoteChanged = { currentNote = it },
                    onSave = {
                        if (currentNote.title.isNotBlank() || currentNote.content.isNotBlank()) {
                            scope.launch {
                                if (isEditing) {
                                    notesViewModel.updateNote(currentNote)
                                } else {
                                    notesViewModel.addNote(currentNote)
                                }
                            }
                            showDialog = false
                            currentNote = Note() // Reset after saving
                        }
                    },
                    onDismiss = {
                        showDialog = false
                        currentNote = Note() // Reset on dismiss
                    },
                    dialogShape = RoundedCornerShape(12.dp),
                    titleTextColor = colors.onSurface,
                    textFieldShape = RoundedCornerShape(8.dp),
                    buttonTextColor = colors.primary
                )
            }
        }
    )
}
@Composable
fun NoteItem(
    note: Note,
    onEdit: (Note) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier, // Added modifier for flexibility
    cardShape: RoundedCornerShape,
    titleColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    iconColor: androidx.compose.ui.graphics.Color,
    deleteIconColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = modifier
            .clickable { onEdit(note) }, // Click to edit the note
        shape = cardShape,
        elevation = CardDefaults.cardElevation(2.dp) // Elevation for some shadow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp) // Padding for better layout
        ) {
            // Note Title
            Text(
                text = note.title,
                fontWeight = FontWeight.Bold, // Bold title
                fontSize = 18.sp, // Title font size
                color = titleColor // Dynamic title color
            )
            Spacer(modifier = Modifier.height(4.dp)) // Spacer between title and content
            // Note Content
            Text(
                text = note.content,
                fontSize = 14.sp, // Content font size
                color = contentColor // Dynamic content color
            )
            // Row for Edit and Delete icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End, // Align icons to the right
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Edit Icon
                IconButton(onClick = { onEdit(note) }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Note",
                        tint = iconColor // Dynamic icon color
                    )
                }
                // Delete Icon
                IconButton(onClick = { onDelete(note.id) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Note",
                        tint = deleteIconColor // Dynamic delete icon color
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditNoteDialog(
    note: Note,
    isEditing: Boolean,
    onNoteChanged: (Note) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    dialogShape: RoundedCornerShape,
    titleTextColor: androidx.compose.ui.graphics.Color,
    textFieldShape: RoundedCornerShape,
    buttonTextColor: androidx.compose.ui.graphics.Color
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isEditing) "Edit Note" else "Add New Note", color = titleTextColor)
        },
        shape = dialogShape,
        text = {
            Column {
                OutlinedTextField(
                    value = note.title,
                    onValueChange = { onNoteChanged(note.copy(title = it)) },
                    label = { Text("Title", color = titleTextColor) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = textFieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = note.content,
                    onValueChange = { onNoteChanged(note.copy(content = it)) },
                    label = { Text("Content", color = titleTextColor) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp), // Use heightIn for better flexibility
                    shape = textFieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text("Save", color = buttonTextColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = buttonTextColor)
            }
        }
    )
}