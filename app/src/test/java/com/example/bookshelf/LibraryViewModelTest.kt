package com.example.bookshelf

import com.example.bookshelf.data.Book
import com.example.bookshelf.ui.LibraryViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest : CoroutineTestRule() {

    private lateinit var repository: FakeBookRepository
    private lateinit var viewModel: LibraryViewModel

    private val book = Book("1", "Kotlin in Action", "Dmitry Jemerov", null)

    @Before
    fun createViewModel() {
        repository = FakeBookRepository()
        viewModel = LibraryViewModel(repository)
    }

    @Test
    fun books_startsEmpty() = runTest {
        backgroundScope.launch { viewModel.books.collect { } }
        advanceUntilIdle()

        assertTrue(viewModel.books.value.isEmpty())
    }

    @Test
    fun books_reflectsSavedBook() = runTest {
        backgroundScope.launch { viewModel.books.collect { } }
        repository.addToLibrary(book)
        advanceUntilIdle()

        assertEquals(1, viewModel.books.value.size)
        assertEquals("Kotlin in Action", viewModel.books.value[0].title)
    }

    @Test
    fun setCompleted_updatesReadStatus() = runTest {
        backgroundScope.launch { viewModel.books.collect { } }
        repository.addToLibrary(book)
        advanceUntilIdle()
        assertFalse(viewModel.books.value[0].isCompleted)

        viewModel.setCompleted(viewModel.books.value[0], true)
        advanceUntilIdle()

        assertTrue(viewModel.books.value[0].isCompleted)
    }

    @Test
    fun delete_removesBookFromLibrary() = runTest {
        backgroundScope.launch { viewModel.books.collect { } }
        repository.addToLibrary(book)
        advanceUntilIdle()

        viewModel.delete(viewModel.books.value[0])
        advanceUntilIdle()

        assertTrue(viewModel.books.value.isEmpty())
    }
}