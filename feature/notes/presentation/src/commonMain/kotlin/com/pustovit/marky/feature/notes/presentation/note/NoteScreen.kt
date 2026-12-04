package com.pustovit.marky.feature.notes.presentation.note

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.ChecklistRow
import com.pustovit.marky.core.designsystem.component.DeleteDialog
import com.pustovit.marky.core.designsystem.component.EditMode
import com.pustovit.marky.core.designsystem.component.EmptyState
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.FormattingToolbar
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.component.MarkdownBulletList
import com.pustovit.marky.core.designsystem.component.MarkdownCodeBlock
import com.pustovit.marky.core.designsystem.component.MarkdownHeading
import com.pustovit.marky.core.designsystem.component.MarkdownLevel
import com.pustovit.marky.core.designsystem.component.MarkdownNumberedList
import com.pustovit.marky.core.designsystem.component.MarkdownParagraph
import com.pustovit.marky.core.designsystem.component.MarkdownQuote
import com.pustovit.marky.core.designsystem.component.Menu
import com.pustovit.marky.core.designsystem.component.MenuItem
import com.pustovit.marky.core.designsystem.component.ModeSegment
import com.pustovit.marky.core.designsystem.component.Snackbar
import com.pustovit.marky.core.designsystem.component.SourceField
import com.pustovit.marky.core.designsystem.component.TitleField
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.files.rememberFileSaver
import com.pustovit.marky.core.presentation.ui.ObserveAsEvents
import com.pustovit.marky.core.presentation.ui.UiText
import com.pustovit.marky.feature.notes.presentation.markdown.MarkdownBlock
import com.pustovit.marky.feature.notes.presentation.markdown.parseNoteMarkdown
import com.pustovit.marky.feature.notes.presentation.markdown.suggestedMarkdownName
import marky.feature.notes.presentation.generated.resources.Res
import marky.feature.notes.presentation.generated.resources.body_placeholder
import marky.feature.notes.presentation.generated.resources.cd_back
import marky.feature.notes.presentation.generated.resources.cd_more
import marky.feature.notes.presentation.generated.resources.cd_more_pinned
import marky.feature.notes.presentation.generated.resources.delete_body
import marky.feature.notes.presentation.generated.resources.delete_named
import marky.feature.notes.presentation.generated.resources.delete_untitled
import marky.feature.notes.presentation.generated.resources.empty_preview_message
import marky.feature.notes.presentation.generated.resources.empty_preview_title
import marky.feature.notes.presentation.generated.resources.export_failed
import marky.feature.notes.presentation.generated.resources.menu_delete
import marky.feature.notes.presentation.generated.resources.menu_export
import marky.feature.notes.presentation.generated.resources.menu_pin
import marky.feature.notes.presentation.generated.resources.menu_unpin
import marky.feature.notes.presentation.generated.resources.title_placeholder
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoteRoot(
    onBack: () -> Unit,
    viewModel: NoteViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            NoteEditorEvent.Close -> onBack()
        }
    }
    val saver = rememberFileSaver { result ->
        if (result is com.pustovit.marky.core.domain.Result.Error) {
            viewModel.onAction(NoteEditorAction.ExportFailed)
        }
    }
    NoteScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = {
            viewModel.onAction(NoteEditorAction.Save)
            onBack()
        },
        onExportClick = {
            saver.launch(
                suggestedMarkdownName(state.title),
                "text/markdown",
                state.text.encodeToByteArray(),
            )
        },
    )
}

@Composable
fun NoteScreen(
    state: NoteEditorState,
    onAction: (NoteEditorAction) -> Unit,
    onBackClick: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    val uriHandler = LocalUriHandler.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .windowInsetsPadding(
                WindowInsets.statusBars.union(WindowInsets.navigationBars).union(WindowInsets.ime),
            ),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            NoteBar(
                mode = state.mode,
                pinned = state.pinned,
                onBackClick = onBackClick,
                onModeChange = { onAction(NoteEditorAction.ModeChanged(it)) },
                onMenuClick = { onAction(NoteEditorAction.MenuClicked) },
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (state.ready && state.mode == EditMode.Preview && state.isBlank) {
                    EmptyState(
                        title = stringResource(Res.string.empty_preview_title),
                        message = stringResource(Res.string.empty_preview_message),
                        icon = FieldIcons.Note,
                        modifier = Modifier.align(Alignment.Center),
                    )
                } else if (state.ready && state.mode == EditMode.Preview) {
                    NotePreview(
                        title = state.title,
                        blocks = state.blocks,
                        onLinkClick = { url -> runCatching { uriHandler.openUri(url) } },
                        onCheckToggle = { onAction(NoteEditorAction.CheckToggled(it)) },
                    )
                } else if (state.ready) {
                    NoteEditor(
                        title = state.title,
                        text = state.text,
                        selectionStart = state.selectionStart,
                        selectionEnd = state.selectionEnd,
                        onTitleChange = { onAction(NoteEditorAction.TitleChanged(it)) },
                        onTextChange = { text, start, end ->
                            onAction(NoteEditorAction.TextChanged(text, start, end))
                        },
                        onSelectionChange = { start, end ->
                            onAction(NoteEditorAction.SelectionChanged(start, end))
                        },
                    )
                }
            }
            if (state.ready && state.mode == EditMode.Edit) {
                FormattingToolbar(onAction = { onAction(NoteEditorAction.FormatClicked(it)) })
            }
        }
        if (state.menuOpen) {
            NoteMenu(
                pinned = state.pinned,
                onDismiss = { onAction(NoteEditorAction.MenuDismissed) },
                onPinClick = { onAction(NoteEditorAction.PinClicked) },
                onExportClick = {
                    onAction(NoteEditorAction.MenuDismissed)
                    onExportClick()
                },
                onDeleteClick = { onAction(NoteEditorAction.DeleteClicked) },
            )
        }
        if (state.confirmDelete) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.scrim)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                DeleteDialog(
                    title = if (state.title.isBlank()) {
                        stringResource(Res.string.delete_untitled)
                    } else {
                        stringResource(Res.string.delete_named, state.title)
                    },
                    body = stringResource(Res.string.delete_body),
                    onCancel = { onAction(NoteEditorAction.DeleteDismissed) },
                    onDelete = { onAction(NoteEditorAction.DeleteConfirmed) },
                )
            }
        }
        state.banner?.let { banner ->
            Snackbar(
                message = banner.asString(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = if (state.mode == EditMode.Edit) 72.dp else 24.dp,
                    ),
            )
        }
    }
}

@Composable
private fun NoteBar(
    mode: EditMode,
    pinned: Boolean,
    onBackClick: () -> Unit,
    onModeChange: (EditMode) -> Unit,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            icon = FieldIcons.Back,
            contentDescription = stringResource(Res.string.cd_back),
            onClick = onBackClick,
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            ModeSegment(mode = mode, onModeChange = onModeChange)
        }
        IconButton(
            icon = FieldIcons.More,
            contentDescription = stringResource(
                if (pinned) Res.string.cd_more_pinned else Res.string.cd_more,
            ),
            onClick = onMenuClick,
        )
    }
}

@Composable
private fun NotePreview(
    title: String,
    blocks: List<MarkdownBlock>,
    onLinkClick: (String) -> Unit,
    onCheckToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, top = 4.dp, end = 18.dp, bottom = 16.dp),
    ) {
        if (title.isNotBlank()) {
            Text(text = title, style = FieldTypography.documentTitle, color = colors.ink)
        }
        NoteMarkdownBlocks(
            blocks = blocks,
            onLinkClick = onLinkClick,
            onCheckToggle = onCheckToggle,
        )
    }
}

@Composable
internal fun NoteMarkdownBlocks(
    blocks: List<MarkdownBlock>,
    onLinkClick: (String) -> Unit,
    onCheckToggle: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> MarkdownHeading(
                    text = block.text,
                    level = block.level,
                    modifier = Modifier.padding(top = if (block.level == MarkdownLevel.H3) 10.dp else 12.dp),
                )
                is MarkdownBlock.Paragraph -> MarkdownParagraph(
                    inlines = block.inlines,
                    onLinkClick = onLinkClick,
                    modifier = Modifier.padding(top = 8.dp),
                )
                is MarkdownBlock.BulletList -> MarkdownBulletList(
                    items = block.items,
                    modifier = Modifier.padding(top = 8.dp),
                )
                is MarkdownBlock.NumberedList -> MarkdownNumberedList(
                    items = block.items,
                    modifier = Modifier.padding(top = 8.dp),
                )
                is MarkdownBlock.Checklist -> Column(modifier = Modifier.padding(top = 8.dp)) {
                    block.items.forEachIndexed { index, item ->
                        ChecklistRow(
                            label = item.label,
                            checked = item.checked,
                            onCheckedChange = onCheckToggle?.let { toggle -> { toggle(item.index) } },
                            modifier = Modifier.padding(top = if (index == 0) 0.dp else 6.dp),
                        )
                    }
                }
                is MarkdownBlock.Quote -> MarkdownQuote(
                    text = block.text,
                    modifier = Modifier.padding(top = 14.dp),
                )
                is MarkdownBlock.Code -> MarkdownCodeBlock(
                    text = block.text,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
        }
    }
}

@Preview(name = "Line break between marks")
@Composable
private fun NoteMarkdownLineBreakPreview() {
    FieldTheme {
        NoteMarkdownBlocks(
            blocks = parseNoteMarkdown("# title\n**bold**\n*italic*\n- dash"),
            onLinkClick = {},
            onCheckToggle = {},
        )
    }
}

@Preview(name = "Line break between marks, dark")
@Composable
private fun NoteMarkdownLineBreakDarkPreview() {
    FieldTheme(darkTheme = true) {
        NoteMarkdownBlocks(
            blocks = parseNoteMarkdown("# title\n**bold**\n*italic*\n- dash"),
            onLinkClick = {},
            onCheckToggle = {},
        )
    }
}

@Composable
private fun NoteEditor(
    title: String,
    text: String,
    selectionStart: Int,
    selectionEnd: Int,
    onTitleChange: (String) -> Unit,
    onTextChange: (String, Int, Int) -> Unit,
    onSelectionChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp),
    ) {
        TitleField(
            value = title,
            onValueChange = onTitleChange,
            placeholder = stringResource(Res.string.title_placeholder),
        )
        SourceField(
            value = text,
            onValueChange = onTextChange,
            selectionStart = selectionStart,
            selectionEnd = selectionEnd,
            onSelectionChange = onSelectionChange,
            placeholder = stringResource(Res.string.body_placeholder),
        )
    }
}

@Composable
private fun NoteMenu(
    pinned: Boolean,
    onDismiss: () -> Unit,
    onPinClick: () -> Unit,
    onExportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        Menu(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 52.dp, end = 10.dp),
        ) {
            MenuItem(
                label = stringResource(if (pinned) Res.string.menu_unpin else Res.string.menu_pin),
                icon = FieldIcons.Pin,
                onClick = onPinClick,
            )
            MenuItem(
                label = stringResource(Res.string.menu_export),
                icon = FieldIcons.Export,
                onClick = onExportClick,
            )
            MenuItem(
                label = stringResource(Res.string.menu_delete),
                icon = FieldIcons.Delete,
                onClick = onDeleteClick,
                danger = true,
            )
        }
    }
}

@Preview(name = "Preview")
@Composable
private fun NotePreviewFilledPreview() {
    FieldTheme { NoteScreenPreview(sampleNote()) }
}

@Preview(name = "Preview, dark")
@Composable
private fun NotePreviewFilledDarkPreview() {
    FieldTheme(darkTheme = true) { NoteScreenPreview(sampleNote()) }
}

@Preview(name = "Edit")
@Composable
private fun NoteEditFilledPreview() {
    FieldTheme { NoteScreenPreview(sampleNote().copy(mode = EditMode.Edit)) }
}

@Preview(name = "Edit, dark")
@Composable
private fun NoteEditFilledDarkPreview() {
    FieldTheme(darkTheme = true) { NoteScreenPreview(sampleNote().copy(mode = EditMode.Edit)) }
}

@Preview(name = "Empty preview")
@Composable
private fun NoteEmptyPreviewPreview() {
    FieldTheme { NoteScreenPreview(NoteEditorState(mode = EditMode.Preview, ready = true)) }
}

@Preview(name = "Empty preview, dark")
@Composable
private fun NoteEmptyPreviewDarkPreview() {
    FieldTheme(darkTheme = true) {
        NoteScreenPreview(NoteEditorState(mode = EditMode.Preview, ready = true))
    }
}

@Preview(name = "Empty edit")
@Composable
private fun NoteEmptyEditPreview() {
    FieldTheme { NoteScreenPreview(NoteEditorState(mode = EditMode.Edit, ready = true)) }
}

@Preview(name = "Empty edit, dark")
@Composable
private fun NoteEmptyEditDarkPreview() {
    FieldTheme(darkTheme = true) {
        NoteScreenPreview(NoteEditorState(mode = EditMode.Edit, ready = true))
    }
}

@Preview(name = "Actions")
@Composable
private fun NoteActionsPreview() {
    FieldTheme { NoteScreenPreview(sampleNote().copy(menuOpen = true)) }
}

@Preview(name = "Actions, dark")
@Composable
private fun NoteActionsDarkPreview() {
    FieldTheme(darkTheme = true) { NoteScreenPreview(sampleNote().copy(menuOpen = true)) }
}

@Preview(name = "Actions, pinned")
@Composable
private fun NotePinnedActionsPreview() {
    FieldTheme { NoteScreenPreview(sampleNote().copy(pinned = true, menuOpen = true, title = "Packing list")) }
}

@Preview(name = "Actions, pinned, dark")
@Composable
private fun NotePinnedActionsDarkPreview() {
    FieldTheme(darkTheme = true) {
        NoteScreenPreview(sampleNote().copy(pinned = true, menuOpen = true, title = "Packing list"))
    }
}

@Preview(name = "Delete")
@Composable
private fun NoteDeletePreview() {
    FieldTheme { NoteScreenPreview(sampleNote().copy(confirmDelete = true)) }
}

@Preview(name = "Delete, dark")
@Composable
private fun NoteDeleteDarkPreview() {
    FieldTheme(darkTheme = true) { NoteScreenPreview(sampleNote().copy(confirmDelete = true)) }
}

@Preview(name = "Opening")
@Composable
private fun NoteOpeningPreview() {
    FieldTheme { NoteScreenPreview(NoteEditorState()) }
}

@Preview(name = "Opening, dark")
@Composable
private fun NoteOpeningDarkPreview() {
    FieldTheme(darkTheme = true) { NoteScreenPreview(NoteEditorState()) }
}

@Preview(name = "Export failed")
@Composable
private fun NoteExportFailedPreview() {
    FieldTheme { NoteScreenPreview(sampleNote().copy(banner = UiText.Resource(Res.string.export_failed))) }
}

@Preview(name = "Export failed, dark")
@Composable
private fun NoteExportFailedDarkPreview() {
    FieldTheme(darkTheme = true) {
        NoteScreenPreview(sampleNote().copy(banner = UiText.Resource(Res.string.export_failed)))
    }
}

@Composable
private fun NoteScreenPreview(state: NoteEditorState) {
    NoteScreen(state = state, onAction = {}, onBackClick = {}, onExportClick = {})
}

private fun sampleNote(): NoteEditorState {
    val text = """
        # Saturday plan

        The **riverside market** opens at eight. Bring the *canvas bag*, the `list.md` from last week, and the [map](https://example.com/riverside).

        ## Stalls

        - Bread from Mara
        - Stone fruit

        ### To pack

        - [x] Cash
        - [ ] Notebook
    """.trimIndent()
    return NoteEditorState(
        title = "Weekend market",
        text = text,
        blocks = parseNoteMarkdown(text),
        mode = EditMode.Preview,
        ready = true,
    )
}
