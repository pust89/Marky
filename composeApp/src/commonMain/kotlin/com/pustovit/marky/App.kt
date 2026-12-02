package com.pustovit.marky

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.EmptyResult
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.NoteLocalDataSource
import com.pustovit.marky.core.files.FilePickError
import com.pustovit.marky.core.files.FileType
import com.pustovit.marky.core.files.rememberFilePicker
import marky.composeapp.generated.resources.Res
import marky.composeapp.generated.resources.compose_multiplatform
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

private val demoNote = Note(
    id = "demo",
    title = "Demo note",
    text = "Stored with Room.",
    pinned = false,
    updatedAtEpochMillis = 0L,
)

@Composable
fun App() {
    App(notes = koinInject())
}

@Composable
fun App(notes: NoteLocalDataSource) {
    MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        var storedTitle by remember { mutableStateOf<String?>(null) }
        var pickedName by remember { mutableStateOf<String?>(null) }
        var pickedText by remember { mutableStateOf<String?>(null) }
        var pickError by remember { mutableStateOf<FilePickError?>(null) }
        val filePicker = rememberFilePicker(type = FileType.Markdown) { result ->
            when (result) {
                is Result.Success -> {
                    pickedName = result.data.name
                    pickedText = result.data.bytes.decodeToString()
                    pickError = null
                }
                is Result.Error -> {
                    pickedName = null
                    pickedText = null
                    pickError = result.error
                }
            }
        }
        LaunchedEffect(notes) {
            notes.upsert(demoNote)
            storedTitle = when (val result = notes.getNotes()) {
                is Result.Success -> result.data.firstOrNull { it.id == demoNote.id }?.title
                is Result.Error -> null
            }
        }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(onClick = { showContent = !showContent }) {
                Text("Click me!")
            }
            Button(onClick = { filePicker.launch() }) {
                Text("Pick a file")
            }
            storedTitle?.let { title ->
                Text(title)
            }
            pickedName?.let { name ->
                Text(name)
            }
            pickedText?.takeIf { it.isNotEmpty() }?.let { text ->
                Text(text)
            }
            pickError?.let { error ->
                Text(error.message())
            }
            AnimatedVisibility(showContent) {
                val greeting = remember { Greeting().greet() }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(painterResource(Res.drawable.compose_multiplatform), null)
                    Text("Compose: $greeting")
                }
            }
        }
    }
}

@Preview
@Composable
fun AppPreview() {
    val notes = remember { PreviewNoteDataSource() }
    App(notes)
}

private fun FilePickError.message(): String {
    return when (this) {
        FilePickError.Unavailable -> "Couldn't open the file picker"
        FilePickError.ReadFailed -> "Couldn't read the file"
    }
}

private class PreviewNoteDataSource : NoteLocalDataSource {
    override suspend fun getNotes(): Result<List<Note>, DataError.Local> {
        return Result.Success(listOf(demoNote))
    }

    override suspend fun upsert(note: Note): EmptyResult<DataError.Local> {
        return Result.Success(Unit)
    }
}
