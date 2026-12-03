package com.pustovit.marky.feature.search.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pustovit.marky.core.designsystem.component.EmptyState
import com.pustovit.marky.core.designsystem.component.FieldIcons
import com.pustovit.marky.core.designsystem.component.IconButton
import com.pustovit.marky.core.designsystem.component.LoadingIndicator
import com.pustovit.marky.core.designsystem.component.NoteCard
import com.pustovit.marky.core.designsystem.component.SearchField
import com.pustovit.marky.core.designsystem.theme.FieldTheme
import com.pustovit.marky.core.designsystem.theme.FieldTypography
import com.pustovit.marky.core.designsystem.theme.LocalFieldColors
import marky.feature.search.presentation.generated.resources.Res
import marky.feature.search.presentation.generated.resources.cd_back
import marky.feature.search.presentation.generated.resources.cd_searching
import marky.feature.search.presentation.generated.resources.empty_message
import marky.feature.search.presentation.generated.resources.empty_title
import marky.feature.search.presentation.generated.resources.no_matches_message
import marky.feature.search.presentation.generated.resources.no_matches_title
import marky.feature.search.presentation.generated.resources.result_count
import marky.feature.search.presentation.generated.resources.search_placeholder
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchRoot(
    onBackClick: () -> Unit,
    onNoteClick: (String) -> Unit,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        onNoteClick = onNoteClick,
    )
}

@Composable
fun SearchScreen(
    state: SearchState,
    onAction: (SearchAction) -> Unit,
    onBackClick: () -> Unit,
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalFieldColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        SearchBar(
            query = state.query,
            onQueryChange = { onAction(SearchAction.QueryChanged(it)) },
            onBackClick = onBackClick,
        )
        when {
            state.query.isBlank() -> SearchEmptyHost {
                EmptyState(
                    title = stringResource(Res.string.empty_title),
                    message = stringResource(Res.string.empty_message),
                    icon = FieldIcons.Search,
                )
            }
            state.isLoading -> SearchEmptyHost {
                LoadingIndicator(contentDescription = stringResource(Res.string.cd_searching))
            }
            state.results.isEmpty() -> SearchEmptyHost {
                EmptyState(
                    title = stringResource(Res.string.no_matches_title),
                    message = stringResource(Res.string.no_matches_message, state.query.trim()),
                    icon = FieldIcons.Search,
                )
            }
            else -> SearchResults(state = state, onNoteClick = onNoteClick)
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            icon = FieldIcons.Back,
            contentDescription = stringResource(Res.string.cd_back),
            onClick = onBackClick,
        )
        SearchField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(Res.string.search_placeholder),
            modifier = Modifier.weight(1f),
            autoFocus = true,
        )
    }
}

@Composable
private fun ColumnScope.SearchEmptyHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .weight(1f),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun ColumnScope.SearchResults(
    state: SearchState,
    onNoteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val highlight = state.query.trim()
    LazyColumn(modifier = modifier.weight(1f).fillMaxWidth()) {
        item(key = "count") {
            Text(
                text = pluralStringResource(Res.plurals.result_count, state.results.size, state.results.size),
                modifier = Modifier.padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 8.dp),
                style = FieldTypography.sectionLabel,
            )
        }
        itemsIndexed(state.results, key = { _, result -> result.id }) { index, result ->
            NoteCard(
                title = result.title,
                preview = result.snippet,
                highlight = highlight,
                onClick = { onNoteClick(result.id) },
                modifier = Modifier.padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (index == state.results.lastIndex) 16.dp else 10.dp,
                ),
            )
        }
    }
}

@Preview(name = "Start typing")
@Composable
private fun SearchIdlePreview() {
    FieldTheme { SearchScreenPreview(SearchState()) }
}

@Preview(name = "Start typing, dark")
@Composable
private fun SearchIdleDarkPreview() {
    FieldTheme(darkTheme = true) { SearchScreenPreview(SearchState()) }
}

@Preview(name = "Results")
@Composable
private fun SearchResultsPreview() {
    FieldTheme { SearchScreenPreview(sampleResults()) }
}

@Preview(name = "Results, dark")
@Composable
private fun SearchResultsDarkPreview() {
    FieldTheme(darkTheme = true) { SearchScreenPreview(sampleResults()) }
}

@Preview(name = "No matches")
@Composable
private fun SearchNoMatchesPreview() {
    FieldTheme { SearchScreenPreview(SearchState(query = "quark")) }
}

@Preview(name = "No matches, dark")
@Composable
private fun SearchNoMatchesDarkPreview() {
    FieldTheme(darkTheme = true) { SearchScreenPreview(SearchState(query = "quark")) }
}

@Preview(name = "Loading")
@Composable
private fun SearchLoadingPreview() {
    FieldTheme { SearchScreenPreview(SearchState(query = "market", isLoading = true)) }
}

@Preview(name = "Loading, dark")
@Composable
private fun SearchLoadingDarkPreview() {
    FieldTheme(darkTheme = true) { SearchScreenPreview(SearchState(query = "market", isLoading = true)) }
}

@Composable
private fun SearchScreenPreview(state: SearchState) {
    SearchScreen(
        state = state,
        onAction = {},
        onBackClick = {},
        onNoteClick = {},
    )
}

private fun sampleResults(): SearchState {
    return SearchState(
        query = "market",
        results = listOf(
            SearchResultUi(
                id = "weekend",
                title = "Weekend market",
                snippet = "The riverside market opens at eight. Bring the canvas bag.",
            ),
            SearchResultUi(
                id = "stalls",
                title = "Saturday stalls",
                snippet = "Get there before the riverside market fills the path.",
            ),
        ),
    )
}
