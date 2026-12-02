package com.pustovit.marky.feature.search.presentation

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
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import marky.feature.search.presentation.generated.resources.Res
import marky.feature.search.presentation.generated.resources.cd_back
import marky.feature.search.presentation.generated.resources.note_list_title
import marky.feature.search.presentation.generated.resources.note_title
import marky.feature.search.presentation.generated.resources.search_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onNoteClick: () -> Unit,
    onNoteListClick: () -> Unit,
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
        IconButton(
            icon = FieldIcons.Back,
            contentDescription = stringResource(Res.string.cd_back),
            onClick = onBackClick,
        )
        Text(
            text = stringResource(Res.string.search_title),
            style = FieldTypography.listTitle,
            color = colors.ink,
        )
        Button(
            text = stringResource(Res.string.note_title),
            onClick = onNoteClick,
        )
        Button(
            text = stringResource(Res.string.note_list_title),
            onClick = onNoteListClick,
        )
    }
}

@Preview(name = "Search")
@Composable
private fun SearchScreenPreview() {
    FieldTheme {
        SearchScreen(onBackClick = {}, onNoteClick = {}, onNoteListClick = {})
    }
}

@Preview(name = "Search, dark")
@Composable
private fun SearchScreenDarkPreview() {
    FieldTheme(darkTheme = true) {
        SearchScreen(onBackClick = {}, onNoteClick = {}, onNoteListClick = {})
    }
}
