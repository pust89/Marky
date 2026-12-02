package com.pustovit.marky.feature.search.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import com.pustovit.marky.core.domain.DataError
import com.pustovit.marky.core.domain.Result
import com.pustovit.marky.core.domain.note.Note
import com.pustovit.marky.feature.search.domain.SearchRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a blank query does not search`() = runTest {
        val repository = FakeSearchRepository()
        val handle = SavedStateHandle()
        val viewModel = SearchViewModel(repository, handle)

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(SearchState())
            viewModel.onAction(SearchAction.QueryChanged(" \n\t"))
            assertThat(awaitItem()).isEqualTo(SearchState(query = " \n\t"))
            expectNoEvents()
        }
        assertThat(repository.queries).isEmpty()
        assertThat(handle.get<String>("query")).isEqualTo(" \n\t")
    }

    @Test
    fun `the repository receives the trimmed query unchanged`() = runTest {
        listOf("👍🏽", "👨‍👩‍👧‍👦", "e\u0301", "%_\\", "заметка", "a".repeat(10_000)).forEach { query ->
            val repository = FakeSearchRepository()
            val viewModel = SearchViewModel(repository, SavedStateHandle())
            viewModel.onAction(SearchAction.QueryChanged(" $query "))
            assertThat(repository.queries, "query=$query").isEqualTo(listOf(query))
        }
    }

    @Test
    fun `results keep repository order and a later emission replaces them`() = runTest {
        val repository = FakeSearchRepository()
        val viewModel = SearchViewModel(repository, SavedStateHandle())

        viewModel.state.test {
            assertThat(awaitItem().isLoading).isFalse()
            viewModel.onAction(SearchAction.QueryChanged("market"))
            assertThat(awaitItem()).isEqualTo(SearchState(query = "market", isLoading = true))
            repository.emit(
                "market",
                Result.Success(
                    listOf(
                        note("weekend", "Weekend market", "The riverside market opens at eight."),
                        note("stalls", "Saturday stalls", "Get there before the riverside market fills the path.", pinned = true),
                    ),
                ),
            )
            assertThat(awaitItem().results).isEqualTo(
                listOf(
                    SearchResultUi("weekend", "Weekend market", "The riverside market opens at eight."),
                    SearchResultUi("stalls", "Saturday stalls", "Get there before the riverside market fills the path."),
                ),
            )
            repository.emit("market", Result.Success(listOf(note("only", "Only market", "market"))))
            assertThat(awaitItem().results.map { it.id }).isEqualTo(listOf("only"))
        }
    }

    @Test
    fun `an empty success finishes loading with no results`() = runTest {
        val repository = FakeSearchRepository()
        val viewModel = SearchViewModel(repository, SavedStateHandle())

        viewModel.state.test {
            skipItems(1)
            viewModel.onAction(SearchAction.QueryChanged("quark"))
            skipItems(1)
            repository.emit("quark", Result.Success(emptyList()))
            assertThat(awaitItem()).isEqualTo(SearchState(query = "quark"))
        }
    }

    @Test
    fun `a search failure finishes loading and clears results`() = runTest {
        val repository = FakeSearchRepository()
        val viewModel = SearchViewModel(repository, SavedStateHandle())

        viewModel.state.test {
            skipItems(1)
            viewModel.onAction(SearchAction.QueryChanged("market"))
            skipItems(1)
            repository.emit("market", Result.Success(listOf(note("weekend", "Weekend market", "market"))))
            skipItems(1)
            viewModel.onAction(SearchAction.QueryChanged("quark"))
            assertThat(awaitItem().results).isEmpty()
            repository.emit("quark", Result.Error(DataError.Local.DISK_FULL))
            val failed = awaitItem()
            assertThat(failed.isLoading).isFalse()
            assertThat(failed.results).isEmpty()
            assertThat(failed.query).isEqualTo("quark")
        }
    }

    @Test
    fun `a result for the previous query does not replace the current one`() = runTest {
        val repository = FakeSearchRepository()
        val viewModel = SearchViewModel(repository, SavedStateHandle())

        viewModel.state.test {
            skipItems(1)
            viewModel.onAction(SearchAction.QueryChanged("m"))
            skipItems(1)
            viewModel.onAction(SearchAction.QueryChanged("ma"))
            assertThat(awaitItem().query).isEqualTo("ma")
            repository.emit("m", Result.Success(listOf(note("old", "Old", "m"))))
            expectNoEvents()
            repository.emit("ma", Result.Success(listOf(note("new", "Market", "ma"))))
            val loaded = awaitItem()
            assertThat(loaded.isLoading).isFalse()
            assertThat(loaded.results.map { it.id }).isEqualTo(listOf("new"))
        }
    }

    @Test
    fun `clearing the query drops results and ignores a late emission`() = runTest {
        val repository = FakeSearchRepository()
        val viewModel = SearchViewModel(repository, SavedStateHandle())

        viewModel.state.test {
            skipItems(1)
            viewModel.onAction(SearchAction.QueryChanged("market"))
            skipItems(1)
            repository.emit("market", Result.Success(listOf(note("weekend", "Weekend market", "market"))))
            skipItems(1)
            viewModel.onAction(SearchAction.QueryChanged(""))
            assertThat(awaitItem()).isEqualTo(SearchState())
            repository.emit("market", Result.Success(listOf(note("late", "Late market", "market"))))
            expectNoEvents()
        }
    }

    @Test
    fun `a restored query starts a search`() = runTest {
        val repository = FakeSearchRepository()
        val viewModel = SearchViewModel(repository, SavedStateHandle(mapOf("query" to "market")))

        viewModel.state.test {
            assertThat(awaitItem()).isEqualTo(SearchState(query = "market", isLoading = true))
        }
        assertThat(repository.queries).isEqualTo(listOf("market"))
    }
}

private class FakeSearchRepository : SearchRepository {
    val queries = mutableListOf<String>()
    private val flows = mutableMapOf<String, MutableSharedFlow<Result<List<Note>, DataError.Local>>>()

    override fun observeSearch(query: String): Flow<Result<List<Note>, DataError.Local>> {
        queries += query
        return flowFor(query)
    }

    fun emit(query: String, result: Result<List<Note>, DataError.Local>) {
        check(flowFor(query).tryEmit(result))
    }

    private fun flowFor(query: String): MutableSharedFlow<Result<List<Note>, DataError.Local>> {
        return flows.getOrPut(query) { MutableSharedFlow(extraBufferCapacity = 8) }
    }
}

private fun note(
    id: String,
    title: String,
    text: String,
    pinned: Boolean = false,
): Note {
    return Note(
        id = id,
        title = title,
        text = text,
        pinned = pinned,
        updatedAtEpochMillis = 1L,
    )
}
