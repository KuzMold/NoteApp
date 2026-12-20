package com.example.noteapp


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CustomColorScheme = lightColorScheme(
    surface = Color(0xFF0091FF),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme (colorScheme = CustomColorScheme) {
                NotesScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen() {
    val context = LocalContext.current
    val dbHelper = remember { NotesDatabaseHelper(context.applicationContext) }
    var notes by remember { mutableStateOf(listOf<Note>()) }
    var showDialogAddText by remember { mutableStateOf(false) }
    var showDialogDataBase by remember { mutableStateOf(false) }
    var selectedNote by remember { mutableStateOf<Note?>(null) }

    LaunchedEffect(Unit) {
        notes = dbHelper.getAllNotes()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Мои прикольные заметки!!!", color = MaterialTheme.colorScheme.primary) })
        },
        floatingActionButton = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(onClick = {
                    dbHelper.clearDataBase()
                    notes = emptyList()
                }) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Очистить Базу данных")
                }
                FloatingActionButton(onClick = {showDialogDataBase = true}) {
                    Icon(Icons.Default.Info, contentDescription = "Открыть Базу данных")
                }
                FloatingActionButton(onClick = { showDialogAddText = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить заметку")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(notes) { note ->
                Card(onClick = {selectedNote = note},modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = note.title, style = MaterialTheme.typography.titleMedium , fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = note.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        if (showDialogDataBase) {
            DataBaseDialog(dbHelper = dbHelper, onDismiss = {showDialogDataBase = false})

        }

        if (showDialogAddText) {
            AddNoteDialog(
                onDismiss = { showDialogAddText = false },
                onSave = { title, content ->

                    val newNote = dbHelper.insertNote(title,content)
                    notes = listOf(newNote) + notes
                    showDialogAddText = false
                }
            )
        }
        selectedNote?.let { note ->
            NoteDetailDialog(note = note, onDismiss = {selectedNote = null},
                onDelete = { noteToDelete ->
                    dbHelper.deleteNote(noteToDelete.id)
                    notes = notes.filterNot { it.id == noteToDelete.id }
                    selectedNote = null
                }
            )
        }
    }
}


@Composable
fun AddNoteDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новая классная заметка", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заголовок") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Текст заметки") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() || content.isNotBlank()) {
                        onSave(title.trim(), content.trim())
                    }
                }
            ) {
                Text("ГАЗ СОХРАНЯТЬ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Я передумал")
            }
        }
    )
}

@Composable
fun NoteDetailDialog(
    note: Note,
    onDismiss: () -> Unit,
    onDelete : (Note) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = note.title.ifBlank { "Без заголовка" },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onDelete(note) },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF0000))
            ) {
                Text("Удалить")
            }
        }
    )
}
@Composable
fun DataBaseDialog(
    onDismiss: () -> Unit,
    dbHelper: NotesDatabaseHelper
) {
    val text: String = remember { dbHelper.getAllNotesInString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "База данных",
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column {
                Text(text)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Окей")
            }
        }
    )
}