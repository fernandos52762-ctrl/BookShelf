package com.example.bookshelf

import com.example.bookshelf.data.Book
import com.example.bookshelf.data.BookEntity
import com.example.bookshelf.data.BookRepository
import com.example.bookshelf.data.toEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow


class FakeBookRepository : BookRepository {

    private val library = MutableStateFlow<List<BookEntity>>(emptyList())
    override val libraryBooks: Flow<List<BookEntity>> = library

    var searchResults: List<Book> = emptyList()
    var errorToThrow: Throwable? = null
    var searchDelayMs: Long = 0L
    var searchCallCount: Int = 0
    var lastQuery: String? = null

    override suspend fun searchBooks(query: String): List<Book> {
        searchCallCount++
        lastQuery = query
        if (searchDelayMs > 0 ) delay(searchDelayMs)
        errorToThrow?.let { throw it }
        return searchResults
    }

    override suspend fun addToLibrary(book: Book) {
        if (library.value.none { it.id == book.id }) {
            library.value = library.value + book.toEntity()
        }
    }

    override suspend fun setCompleted(bookId: String, completed: Boolean) {
        library.value = library.value.map {
            if (it.id == bookId) it.copy(isCompleted = completed) else it
        }
    }

    override suspend fun removeFromLibrary(book: BookEntity) {
        library.value = library.value.filterNot { it.id == book.id }
    }
}