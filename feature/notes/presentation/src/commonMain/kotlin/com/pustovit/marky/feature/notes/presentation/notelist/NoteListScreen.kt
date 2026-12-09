package com.pustovit.marky.feature.notes.presentation.notelist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.CreateButton
import com.pustovit.marky.core.designsystem.component.EmptyState
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.core.designsystem.component.MainTabBar
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.component.MarkdownInline
import com.pustovit.marky.core.designsystem.component.NoteCard
import com.pustovit.marky.feature.notes.presentation.markdown.MarkdownBlock
import com.pustovit.marky.feature.notes.presentation.note.NoteMarkdownBlocks
import com.pustovit.marky.core.designsystem.component.Snackbar
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.files.FileType
import com.pustovit.marky.core.files.rememberFilePicker
import com.pustovit.marky.core.presentation.ui.UiText
import marky.feature.notes.presentation.generated.resources.Res
import marky.feature.notes.presentation.generated.resources.cd_import
import marky.feature.notes.presentation.generated.resources.cd_search
import marky.feature.notes.presentation.generated.resources.empty_message
import marky.feature.notes.presentation.generated.resources.empty_title
import marky.feature.notes.presentation.generated.resources.import_failed
import marky.feature.notes.presentation.generated.resources.meta_date
import marky.feature.notes.presentation.generated.resources.meta_hours_ago
import marky.feature.notes.presentation.generated.resources.meta_minutes_ago
import marky.feature.notes.presentation.generated.resources.meta_pinned
import marky.feature.notes.presentation.generated.resources.meta_yesterday
import marky.feature.notes.presentation.generated.resources.month_apr
import marky.feature.notes.presentation.generated.resources.month_aug
import marky.feature.notes.presentation.generated.resources.month_dec
import marky.feature.notes.presentation.generated.resources.month_feb
import marky.feature.notes.presentation.generated.resources.month_jan
import marky.feature.notes.presentation.generated.resources.month_jul
import marky.feature.notes.presentation.generated.resources.month_jun
import marky.feature.notes.presentation.generated.resources.month_mar
import marky.feature.notes.presentation.generated.resources.month_may
import marky.feature.notes.presentation.generated.resources.month_nov
import marky.feature.notes.presentation.generated.resources.month_oct
import marky.feature.notes.presentation.generated.resources.month_sep
import marky.feature.notes.presentation.generated.resources.notes_title
import marky.feature.notes.presentation.generated.resources.section_pinned
import marky.feature.notes.presentation.generated.resources.section_recent
import marky.feature.notes.presentation.generated.resources.weekday_friday
import marky.feature.notes.presentation.generated.resources.weekday_monday
import marky.feature.notes.presentation.generated.resources.weekday_saturday
import marky.feature.notes.presentation.generated.resources.weekday_sunday
import marky.feature.notes.presentation.generated.resources.weekday_thursday
import marky.feature.notes.presentation.generated.resources.weekday_tuesday
import marky.feature.notes.presentation.generated.resources.weekday_wednesday
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoteListRoot(
    onNoteClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onCreateClick: () -> Unit,
    viewModel: NoteListViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val picker = rememberFilePicker(FileType.Markdown) { result ->
        when (result) {
            is Result.Success -> viewModel.onAction(NoteListAction.ImportPicked(result.data))
            is Result.Error -> viewModel.onAction(NoteListAction.ImportFailed)
        }
    }
    NoteListScreen(
        state = state,
        onNoteClick = onNoteClick,
        onSearchClick = onSearchClick,
        onImportClick = { picker.launch() },
        onCreateClick = onCreateClick,
    )
}

@Composable
fun NoteListScreen(
    state: NoteListState,
    onNoteClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        if (state.isEmpty) {
            Column(modifier = Modifier.fillMaxSize()) {
                NotesListHeader(onSearchClick = onSearchClick, onImportClick = onImportClick)
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        title = stringResource(Res.string.empty_title),
                        message = stringResource(Res.string.empty_message),
                        icon = FieldIcons.Note,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                item(key = "header") {
                    NotesListHeader(onSearchClick = onSearchClick, onImportClick = onImportClick)
                }
                if (state.pinned.isNotEmpty()) {
                    item(key = "pinned-label") {
                        SectionLabel(text = stringResource(Res.string.section_pinned))
                    }
                    itemsIndexed(state.pinned, key = { _, note -> "pinned-${note.id}" }) { index, note ->
                        NoteRow(
                            note = note,
                            isLast = index == state.pinned.lastIndex,
                            onClick = { onNoteClick(note.id) },
                        )
                    }
                }
                if (state.recent.isNotEmpty()) {
                    item(key = "recent-label") {
                        SectionLabel(text = stringResource(Res.string.section_recent))
                    }
                    itemsIndexed(state.recent, key = { _, note -> "recent-${note.id}" }) { index, note ->
                        NoteRow(
                            note = note,
                            isLast = index == state.recent.lastIndex,
                            onClick = { onNoteClick(note.id) },
                        )
                    }
                }
            }
        }
        state.importError?.let { error ->
            Snackbar(
                message = error.asString(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            )
        }
        CreateButton(
            onClick = onCreateClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 20.dp,
                    bottom = if (state.importError == null) 16.dp else 84.dp,
                ),
        )
    }
}

@Composable
private fun NotesListHeader(
    onSearchClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = stringResource(Res.string.notes_title),
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp, top = 4.dp, bottom = 8.dp),
            style = FieldTypography.listTitle,
            color = colors.ink,
        )
        IconButton(
            icon = FieldIcons.Search,
            contentDescription = stringResource(Res.string.cd_search),
            onClick = onSearchClick,
        )
        IconButton(
            icon = FieldIcons.Import,
            contentDescription = stringResource(Res.string.cd_import),
            onClick = onImportClick,
        )
    }
}

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier.padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 8.dp),
        style = FieldTypography.sectionLabel,
    )
}

@Composable
private fun NoteRow(
    note: NoteCardUi,
    isLast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val edited = note.editedAt.label()
    val uriHandler = LocalUriHandler.current
    NoteCard(
        title = note.title,
        body = {
            NoteMarkdownBlocks(
                blocks = note.blocks,
                onLinkClick = { url -> runCatching { uriHandler.openUri(url) } },
                onCheckToggle = null,
            )
        },
        meta = if (note.pinned) stringResource(Res.string.meta_pinned, edited) else edited,
        onClick = onClick,
        modifier = modifier.padding(
            start = 16.dp,
            end = 16.dp,
            bottom = if (isLast) 0.dp else 10.dp,
        ),
    )
}

@Composable
private fun EditedAt.label(): String {
    return when (this) {
        is EditedAt.MinutesAgo -> stringResource(Res.string.meta_minutes_ago, minutes)
        is EditedAt.HoursAgo -> stringResource(Res.string.meta_hours_ago, hours)
        EditedAt.Yesterday -> stringResource(Res.string.meta_yesterday)
        is EditedAt.Weekday -> stringResource(day.label())
        is EditedAt.FullDate -> stringResource(Res.string.meta_date, day, stringResource(month.label()), year)
    }
}

private fun NoteWeekday.label() = when (this) {
    NoteWeekday.Monday -> Res.string.weekday_monday
    NoteWeekday.Tuesday -> Res.string.weekday_tuesday
    NoteWeekday.Wednesday -> Res.string.weekday_wednesday
    NoteWeekday.Thursday -> Res.string.weekday_thursday
    NoteWeekday.Friday -> Res.string.weekday_friday
    NoteWeekday.Saturday -> Res.string.weekday_saturday
    NoteWeekday.Sunday -> Res.string.weekday_sunday
}

private fun Int.label() = when (this) {
    1 -> Res.string.month_jan
    2 -> Res.string.month_feb
    3 -> Res.string.month_mar
    4 -> Res.string.month_apr
    5 -> Res.string.month_may
    6 -> Res.string.month_jun
    7 -> Res.string.month_jul
    8 -> Res.string.month_aug
    9 -> Res.string.month_sep
    10 -> Res.string.month_oct
    11 -> Res.string.month_nov
    else -> Res.string.month_dec
}

@Preview(name = "Populated", widthDp = 390, heightDp = 844)
@Composable
private fun NoteListPopulatedPreview() {
    FieldTheme { NoteListScreenPreview(sampleNotes()) }
}

@Preview(name = "Populated, dark", widthDp = 390, heightDp = 844)
@Composable
private fun NoteListPopulatedDarkPreview() {
    FieldTheme(darkTheme = true) { NoteListScreenPreview(sampleNotes()) }
}

@Preview(name = "Empty", widthDp = 390, heightDp = 844)
@Composable
private fun NoteListEmptyPreview() {
    FieldTheme { NoteListScreenPreview(NoteListState()) }
}

@Preview(name = "Empty, dark", widthDp = 390, heightDp = 844)
@Composable
private fun NoteListEmptyDarkPreview() {
    FieldTheme(darkTheme = true) { NoteListScreenPreview(NoteListState()) }
}

@Preview(name = "Import failed", widthDp = 390, heightDp = 844)
@Composable
private fun NoteListImportFailedPreview() {
    FieldTheme {
        NoteListScreenPreview(
            sampleNotes().copy(importError = UiText.Resource(Res.string.import_failed)),
        )
    }
}

@Preview(name = "Import failed, dark", widthDp = 390, heightDp = 844)
@Composable
private fun NoteListImportFailedDarkPreview() {
    FieldTheme(darkTheme = true) {
        NoteListScreenPreview(
            sampleNotes().copy(importError = UiText.Resource(Res.string.import_failed)),
        )
    }
}

@Composable
private fun NoteListScreenPreview(state: NoteListState) {
    val colors = LocalFieldColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        NoteListScreen(
            state = state,
            onNoteClick = {},
            onSearchClick = {},
            onImportClick = {},
            onCreateClick = {},
            modifier = Modifier.weight(1f),
        )
        MainTabBar(
            selected = MainTab.Notes,
            onTasksClick = {},
            onNotesClick = {},
            onWeatherClick = {},
        )
    }
}

private fun plainBlocks(text: String): List<MarkdownBlock> {
    return listOf(MarkdownBlock.Paragraph(listOf(MarkdownInline.Plain(text))))
}

private fun sampleNotes(): NoteListState {
    return NoteListState(
        pinned = listOf(
            NoteCardUi(
                id = "packing",
                title = "Packing list",
                blocks = plainBlocks("Cash, tote, notebook, and the charger that always gets left."),
                editedAt = EditedAt.Yesterday,
                pinned = true,
            ),
        ),
        recent = listOf(
            NoteCardUi(
                id = "market",
                title = "Weekend market",
                blocks = plainBlocks("The riverside market opens at eight. Bring the canvas bag."),
                editedAt = EditedAt.HoursAgo(2),
                pinned = false,
            ),
            NoteCardUi(
                id = "camera",
                title = "Camera settings",
                blocks = plainBlocks("ISO 200 outdoors, f/4 if the light holds through the morning."),
                editedAt = EditedAt.Yesterday,
                pinned = false,
            ),
            NoteCardUi(
                id = "bread",
                title = "Bread",
                blocks = plainBlocks("Start the levain the night before. Bake in a hot pot."),
                editedAt = EditedAt.Weekday(NoteWeekday.Monday),
                pinned = false,
            ),
        ),
    )
}
