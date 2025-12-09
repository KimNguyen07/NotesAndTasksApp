package com.example.notesandtasksapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notesandtasksapp.ui.components.NoteItem
import com.example.notesandtasksapp.viewmodel.MainViewModel


@Composable
fun NotesScreen(
    viewModel: MainViewModel,
    onOpenTasks: () -> Unit,
    onBackToLogin: () -> Unit  // thêm callback
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    val notes by viewModel.notesState.collectAsState(initial = emptyList())
    val currentUser by viewModel.currentUser.collectAsState(initial = null)
    val currentUserId by viewModel.currentUserId.collectAsState(initial = null)

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        // Display current user info
        currentUser?.let { user ->
            Text(
                text = "Welcome, ${user.username}!",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Input Note Title ---
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Content") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (currentUserId == null) {
                    // Show error or do nothing
                    return@Button
                }
                if (title.isNotBlank() || content.isNotBlank()) {
                    viewModel.addNote(title.trim(), content.trim())   // thêm note vào ViewModel
                    title = ""      // reset title sau khi thêm
                    content = ""    // reset content sau khi thêm
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = currentUserId != null
        ) {
            Text("Add Note")
        }
        
        if (currentUserId == null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Please login to add notes",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onOpenTasks,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Go to Tasks")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- List Notes ---
        if (notes.isEmpty()) {
            Text("No notes yet.", style = MaterialTheme.typography.bodyLarge)
        } else {
            LazyColumn {
                items(notes, key = { it.id }) { note ->
                    NoteItem(
                        note = note,
                        onDelete = { viewModel.removeNote(note.id) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}