package com.example.bookshelf

import com.example.bookshelf.data.Book
import com.example.bookshelf.ui.SearchUiState
import com.example.bookshelf.ui.SearchViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest : CoroutineTestRule() {

    private lateinit var repository: FakeBookRepository
    private lateinit var viewModel: SearchViewModel

    private val kotlinBook = Book("1", "Kotlin in Action", "Dmitry Jemerov", null)

    @Before
    fun createViewModel() {
        repository = FakeBookRepository()
        viewModel = SearchViewModel(repository)
    }

    @Test
    fun initialState_isIdle() {
        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun search_emitsLoading_thenSuccess() = runTest {
        repository.searchResults = listOf(kotlinBook)
        repository.searchDelayMs = 100

        viewModel.search("kotlin")
        runCurrent()
        assertEquals(SearchUiState.Loading, viewModel.uiState.value)

        advanceUntilIdle()
        assertEquals(SearchUiState.Success(listOf(kotlinBook)), viewModel.uiState.value)
    }

    @Test
    fun search_withIOException_emitsErrorState() = runTest {
        repository.errorToThrow = IOException("offline")

        viewModel.search("kotlin")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is SearchUiState.Error)
    }

    @Test
    fun search_withBlankQuery_staysIdleAndDoesNotCallRepository() = runTest {
        viewModel.search("   ")
        advanceUntilIdle()

        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
        assertEquals(0, repository.searchCallCount)
    }

    @Test
    fun retry_afterError_reusesLastQueryAndSucceeds() = runTest {
        repository.errorToThrow = IOException("offline")
        viewModel.search("kotlin")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SearchUiState.Error)

        repository.errorToThrow = null
        repository.searchResults = listOf(kotlinBook)
        viewModel.retry()
        advanceUntilIdle()

        assertEquals("kotlin", repository.lastQuery)
        assertEquals(SearchUiState.Success(listOf(kotlinBook)), viewModel.uiState.value)
    }

    @Test
    fun addToLibrary_updatesSavedIds() = runTest {
        backgroundScope.launch { viewModel.savedIds.collect { } }
        advanceUntilIdle()
        assertTrue(viewModel.savedIds.value.isEmpty())

        viewModel.addToLibrary(kotlinBook)
        advanceUntilIdle()

        assertEquals(setOf("1"), viewModel.savedIds.value)
    }
}
