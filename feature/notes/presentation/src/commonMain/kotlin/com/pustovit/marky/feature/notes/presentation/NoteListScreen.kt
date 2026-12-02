package com.pustovit.marky.feature.notes.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.component.Button
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import marky.feature.notes.presentation.generated.resources.Res
import marky.feature.notes.presentation.generated.resources.note_list_title
import marky.feature.notes.presentation.generated.resources.note_title
import marky.feature.notes.presentation.generated.resources.search_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoteListScreen(
    onNoteClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .safeContentPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.note_list_title),
            style = FieldTypography.listTitle,
            color = colors.ink,
        )
        Button(
            text = stringResource(Res.string.note_title),
            onClick = onNoteClick,
        )
        Button(
            text = stringResource(Res.string.search_title),
            onClick = onSearchClick,
        )
    }
}

@Preview(name = "Note List")
@Composable
private fun NoteListScreenPreview() {
    FieldTheme {
        NoteListScreen(onNoteClick = {}, onSearchClick = {})
    }
}

@Preview(name = "Note List, dark")
@Composable
private fun NoteListScreenDarkPreview() {
    FieldTheme(darkTheme = true) {
        NoteListScreen(onNoteClick = {}, onSearchClick = {})
    }
}
