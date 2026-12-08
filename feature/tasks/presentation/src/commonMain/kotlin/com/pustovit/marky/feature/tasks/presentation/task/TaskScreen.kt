package com.pustovit.marky.feature.tasks.presentation.task

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.DeleteDialog
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.component.SourceField
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import com.pustovit.marky.core.presentation.ui.ObserveAsEvents
import marky.feature.tasks.presentation.generated.resources.Res
import marky.feature.tasks.presentation.generated.resources.cd_back
import marky.feature.tasks.presentation.generated.resources.cd_delete
import marky.feature.tasks.presentation.generated.resources.delete_body
import marky.feature.tasks.presentation.generated.resources.delete_named
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TaskRoot(
    onBack: () -> Unit,
    viewModel: TaskViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            TaskEditorEvent.Close -> onBack()
        }
    }
    TaskScreen(
        state = state,
        onAction = viewModel::onAction,
        onBack = {
            viewModel.onAction(TaskAction.Save)
            onBack()
        },
    )
}

@Composable
fun TaskScreen(
    state: TaskEditorState,
    onAction: (TaskAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding(),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                icon = FieldIcons.Back,
                contentDescription = stringResource(Res.string.cd_back),
                onClick = onBack,
            )
            Box(modifier = Modifier.weight(1f))
            IconButton(
                icon = FieldIcons.Delete,
                contentDescription = stringResource(Res.string.cd_delete),
                onClick = { onAction(TaskAction.DeleteClicked) },
            )
        }
        if (state.ready) {
            SourceField(
                value = state.text,
                onValueChange = { text, start, end ->
                    onAction(TaskAction.TextChanged(text, start, end))
                },
                selectionStart = state.selectionStart,
                selectionEnd = state.selectionEnd,
                onSelectionChange = { start, end ->
                    onAction(TaskAction.SelectionChanged(start, end))
                },
                placeholder = "",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 52.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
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
                    title = stringResource(Res.string.delete_named, state.firstLine),
                    body = stringResource(Res.string.delete_body),
                    onCancel = { onAction(TaskAction.DeleteDismissed) },
                    onDelete = { onAction(TaskAction.DeleteConfirmed) },
                )
            }
        }
    }
}

@Preview(name = "Text", widthDp = 390, heightDp = 844)
@Composable
private fun TaskTextPreview() {
    FieldTheme { TaskScreenPreview(sampleTask()) }
}

@Preview(name = "Text, dark", widthDp = 390, heightDp = 844)
@Composable
private fun TaskTextDarkPreview() {
    FieldTheme(darkTheme = true) { TaskScreenPreview(sampleTask()) }
}

@Preview(name = "Delete", widthDp = 390, heightDp = 844)
@Composable
private fun TaskDeletePreview() {
    FieldTheme { TaskScreenPreview(sampleTask().copy(confirmDelete = true)) }
}

@Preview(name = "Delete, dark", widthDp = 390, heightDp = 844)
@Composable
private fun TaskDeleteDarkPreview() {
    FieldTheme(darkTheme = true) { TaskScreenPreview(sampleTask().copy(confirmDelete = true)) }
}

@Composable
private fun TaskScreenPreview(state: TaskEditorState) {
    TaskScreen(state = state, onAction = {}, onBack = {})
}

private fun sampleTask(): TaskEditorState {
    val text = "Buy coffee beans\nThe riverside stall opens at eight. Get the dark roast if they have it."
    return TaskEditorState(
        text = text,
        selectionStart = "Buy coffee beans".length,
        selectionEnd = "Buy coffee beans".length,
        ready = true,
    )
}
