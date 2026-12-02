package com.pustovit.marky

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pustovit.marky.core.designsystem.component.ChecklistRow
import com.pustovit.marky.core.designsystem.component.CreateButton
import com.pustovit.marky.core.designsystem.component.DeleteDialog
import com.pustovit.marky.core.designsystem.component.EditMode
import com.pustovit.marky.core.designsystem.component.EmptyState
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.FormattingToolbar
import com.pustovit.marky.core.designsystem.component.IconButton as DesignIconButton
import com.pustovit.marky.core.designsystem.component.MarkdownBulletList
import com.pustovit.marky.core.designsystem.component.MarkdownCodeBlock
import com.pustovit.marky.core.designsystem.component.MarkdownHeading
import com.pustovit.marky.core.designsystem.component.MarkdownInline
import com.pustovit.marky.core.designsystem.component.MarkdownLevel
import com.pustovit.marky.core.designsystem.component.MarkdownNumberedList
import com.pustovit.marky.core.designsystem.component.MarkdownParagraph
import com.pustovit.marky.core.designsystem.component.MarkdownQuote
import com.pustovit.marky.core.designsystem.component.Menu
import com.pustovit.marky.core.designsystem.component.MenuItem
import com.pustovit.marky.core.designsystem.component.ModeSegment
import com.pustovit.marky.core.designsystem.component.NoteCard
import com.pustovit.marky.core.designsystem.component.SearchField
import com.pustovit.marky.core.designsystem.component.Snackbar as DesignSnackbar
import com.pustovit.marky.core.designsystem.component.TitleField
import com.pustovit.marky.core.designsystem.component.Button as DesignButton
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

import marky.composeapp.generated.resources.Res
import marky.composeapp.generated.resources.cancel
import marky.composeapp.generated.resources.cd_search
import marky.composeapp.generated.resources.check_cash
import marky.composeapp.generated.resources.check_notebook
import marky.composeapp.generated.resources.compose_multiplatform
import marky.composeapp.generated.resources.delete
import marky.composeapp.generated.resources.delete_body
import marky.composeapp.generated.resources.delete_title
import marky.composeapp.generated.resources.empty_body
import marky.composeapp.generated.resources.empty_title
import marky.composeapp.generated.resources.export
import marky.composeapp.generated.resources.md_bread
import marky.composeapp.generated.resources.md_camera
import marky.composeapp.generated.resources.md_code
import marky.composeapp.generated.resources.md_code_block
import marky.composeapp.generated.resources.md_em
import marky.composeapp.generated.resources.md_fruit
import marky.composeapp.generated.resources.md_h1
import marky.composeapp.generated.resources.md_h2_leaving
import marky.composeapp.generated.resources.md_h2_stalls
import marky.composeapp.generated.resources.md_h2_weather
import marky.composeapp.generated.resources.md_h3
import marky.composeapp.generated.resources.md_leave
import marky.composeapp.generated.resources.md_link
import marky.composeapp.generated.resources.md_link_url
import marky.composeapp.generated.resources.md_plain_before
import marky.composeapp.generated.resources.md_plain_code
import marky.composeapp.generated.resources.md_plain_end
import marky.composeapp.generated.resources.md_plain_link
import marky.composeapp.generated.resources.md_plain_mid
import marky.composeapp.generated.resources.md_quote
import marky.composeapp.generated.resources.md_strong
import marky.composeapp.generated.resources.note_meta
import marky.composeapp.generated.resources.note_preview
import marky.composeapp.generated.resources.note_title
import marky.composeapp.generated.resources.pin
import marky.composeapp.generated.resources.search_notes
import marky.composeapp.generated.resources.snackbar_import_failed
import marky.composeapp.generated.resources.title_placeholder

@Composable
@Preview
fun App() {
    MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Button(onClick = { showContent = !showContent }) {
                Text("Click me!")
            }
            FieldTheme {
                FieldComponents()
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

@Composable
private fun FieldComponents() {
    var mode by remember { mutableStateOf(EditMode.Preview) }
    var query by remember { mutableStateOf("") }
    val noteTitle = stringResource(Res.string.note_title)
    var title by remember(noteTitle) { mutableStateOf(noteTitle) }
    var notebookChecked by remember { mutableStateOf(false) }
    var cashChecked by remember { mutableStateOf(true) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocalFieldColors.current.bg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        DesignButton(
            text = stringResource(Res.string.cancel),
            onClick = {},
        )
        DesignIconButton(
            icon = FieldIcons.Search,
            contentDescription = stringResource(Res.string.cd_search),
            onClick = {},
        )
        CreateButton(onClick = {})
        Menu {
            MenuItem(
                label = stringResource(Res.string.pin),
                icon = FieldIcons.Pin,
                onClick = {},
            )
            MenuItem(
                label = stringResource(Res.string.export),
                icon = FieldIcons.Export,
                onClick = {},
            )
            MenuItem(
                label = stringResource(Res.string.delete),
                icon = FieldIcons.Delete,
                onClick = {},
                danger = true,
            )
        }
        ModeSegment(mode = mode, onModeChange = { mode = it })
        SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = stringResource(Res.string.search_notes),
        )
        TitleField(
            value = title,
            onValueChange = { title = it },
            placeholder = stringResource(Res.string.title_placeholder),
        )
        NoteCard(
            title = stringResource(Res.string.note_title),
            preview = stringResource(Res.string.note_preview),
            meta = stringResource(Res.string.note_meta),
            onClick = {},
        )
        ChecklistRow(
            label = stringResource(Res.string.check_notebook),
            checked = notebookChecked,
            onCheckedChange = { notebookChecked = it },
        )
        FormattingToolbar(onAction = {})
        DesignSnackbar(message = stringResource(Res.string.snackbar_import_failed))
        DeleteDialog(
            title = stringResource(Res.string.delete_title),
            body = stringResource(Res.string.delete_body),
            onCancel = {},
            onDelete = {},
        )
        EmptyState(
            title = stringResource(Res.string.empty_title),
            message = stringResource(Res.string.empty_body),
            icon = FieldIcons.Note,
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MarkdownHeading(text = stringResource(Res.string.md_h1), level = MarkdownLevel.H1)
            MarkdownParagraph(
                inlines = listOf(
                    MarkdownInline.Plain(stringResource(Res.string.md_plain_before)),
                    MarkdownInline.Strong(stringResource(Res.string.md_strong)),
                    MarkdownInline.Plain(stringResource(Res.string.md_plain_mid)),
                    MarkdownInline.Emphasis(stringResource(Res.string.md_em)),
                    MarkdownInline.Plain(stringResource(Res.string.md_plain_code)),
                    MarkdownInline.Code(stringResource(Res.string.md_code)),
                    MarkdownInline.Plain(stringResource(Res.string.md_plain_link)),
                    MarkdownInline.Link(
                        stringResource(Res.string.md_link),
                        stringResource(Res.string.md_link_url),
                    ),
                    MarkdownInline.Plain(stringResource(Res.string.md_plain_end)),
                ),
                onLinkClick = {},
            )
            MarkdownHeading(text = stringResource(Res.string.md_h2_stalls), level = MarkdownLevel.H2)
            MarkdownBulletList(
                items = listOf(
                    stringResource(Res.string.md_bread),
                    stringResource(Res.string.md_fruit),
                ),
            )
            MarkdownHeading(text = stringResource(Res.string.md_h2_leaving), level = MarkdownLevel.H2)
            MarkdownNumberedList(
                items = listOf(
                    stringResource(Res.string.md_camera),
                    stringResource(Res.string.md_leave),
                ),
            )
            MarkdownHeading(text = stringResource(Res.string.md_h3), level = MarkdownLevel.H3)
            ChecklistRow(
                label = stringResource(Res.string.check_cash),
                checked = cashChecked,
                onCheckedChange = { cashChecked = it },
            )
            ChecklistRow(
                label = stringResource(Res.string.check_notebook),
                checked = notebookChecked,
                onCheckedChange = { notebookChecked = it },
            )
            MarkdownHeading(text = stringResource(Res.string.md_h2_weather), level = MarkdownLevel.H2)
            MarkdownQuote(text = stringResource(Res.string.md_quote))
            MarkdownCodeBlock(text = stringResource(Res.string.md_code_block))
        }
    }
}
